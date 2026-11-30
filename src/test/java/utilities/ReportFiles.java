package utilities;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;

/**
 * The report files the customer app saves to the phone's Download folder: pulled to target/report-downloads, removed
 * from the phone (only the file the test saved), and read. Excel files are read straight from their XML (sheet names,
 * rows, the "Info" sheet), the Health report is a .zip holding one Excel file, PDFs are read as text with iText.
 */
public final class ReportFiles {

    public static final Path LOCAL = Paths.get("target", "report-downloads");
    private static final String PHONE_FOLDER = "/sdcard/Download/";

    private ReportFiles() {
    }

    /** One sheet: its name and its rows, every row as many cells as its last filled column (blank cells ""). */
    public record Sheet(String name, List<List<String>> rows) {
    }

    /** What a report file holds: its sheets (Excel) or its text (PDF). */
    public record Content(String fileName, String kind, List<Sheet> sheets, String pdfText, int pdfPages) {

        public Sheet sheet(String name) {
            for (Sheet s : sheets) if (s.name().equalsIgnoreCase(name)) return s;
            return null;
        }

        /** The "Info" sheet as label -> value ("Report Title" -> "Unit Reason Summary Report"); empty when there is none. */
        public Map<String, String> info() {
            Map<String, String> info = new LinkedHashMap<>();
            Sheet s = sheet("Info");
            if (s == null) return info;
            for (List<String> row : s.rows()) {
                if (row.size() >= 2 && !row.get(0).isBlank() && !row.get(1).isBlank()) info.put(row.get(0).trim(), row.get(1).trim());
            }
            return info;
        }

        /**
         * Rows of the first sheet under its header row, blank rows left out. The header is the first row with three or
         * more filled cells: App Usage puts a title row and a "From Date | ... | To Date | ..." row above it.
         */
        public int firstSheetDataRows() {
            if (sheets.isEmpty()) return 0;
            boolean header = false;
            int rows = 0;
            for (List<String> row : sheets.get(0).rows()) {
                long filled = row.stream().filter(c -> !c.isBlank()).count();
                if (!header) {
                    header = filled >= 3 && !row.get(0).equalsIgnoreCase("From Date");
                    continue;
                }
                if (filled > 0) rows++;
            }
            return rows;
        }

        /** Every cell of every sheet, or the PDF's text: for "does the file name X anywhere". */
        public String allText() {
            if (pdfText != null) return pdfText;
            StringBuilder all = new StringBuilder();
            for (Sheet s : sheets) for (List<String> row : s.rows()) all.append(String.join(" | ", row)).append('\n');
            return all.toString();
        }

        public String summary() {
            if ("pdf".equals(kind)) return fileName + ": PDF, " + pdfPages + " page(s), " + pdfText.length() + " characters";
            List<String> names = new ArrayList<>();
            for (Sheet s : sheets) names.add(s.name() + " (" + s.rows().size() + " rows)");
            return fileName + ": " + kind + ", sheets " + names;
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE PHONE
    // ═══════════════════════════════════════════════════════

    /** The names in the phone's Download folder: taken before a download, so the file it adds is told apart. */
    public static java.util.Set<String> phoneDownloads() {
        String listing = new String(adb("shell", "ls", "-1", PHONE_FOLDER), StandardCharsets.UTF_8);
        java.util.Set<String> names = new java.util.LinkedHashSet<>();
        for (String line : listing.split("\\r?\\n")) if (!line.isBlank()) names.add(line.trim());
        return names;
    }

    /**
     * The one file the download added to the phone's Download folder: in the folder now, not in it before, and named as
     * the Save screen showed ("name.xlsx", or "name.pdf (1)" when the folder held that name). Null when there is not
     * exactly one such file - nothing else in the folder is ever taken or removed.
     */
    public static String addedFile(java.util.Set<String> before, String shownName) {
        String stem = shownName.contains(".") ? shownName.substring(0, shownName.lastIndexOf('.')) : shownName;
        List<String> added = new ArrayList<>();
        for (String name : phoneDownloads()) if (!before.contains(name) && name.startsWith(stem)) added.add(name);
        return added.size() == 1 ? added.get(0) : null;
    }

    /** Copies the file a download added (see {@link #addedFile}) to target/report-downloads, then removes it from the phone. */
    public static Path pullAdded(String phoneName) {
        try {
            Files.createDirectories(LOCAL);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Path local = LOCAL.resolve(phoneName.replace(' ', '_').replace("(", "").replace(")", ""));
        adb("pull", PHONE_FOLDER + phoneName, local.toAbsolutePath().toString());
        if (!Files.isRegularFile(local)) throw new IllegalStateException("adb pull of " + PHONE_FOLDER + phoneName + " left no file at " + local.toAbsolutePath());
        adb("shell", "rm", "'" + PHONE_FOLDER + phoneName.replace("'", "'\\''") + "'");
        return local;
    }

    /** A fling on the phone's screen: Flutter lists take a short adb swipe as a fling where a W3C move does not. */
    public static void phoneSwipe(int x1, int y1, int x2, int y2, int millis) {
        adb("shell", "input", "swipe", String.valueOf(x1), String.valueOf(y1), String.valueOf(x2), String.valueOf(y2), String.valueOf(millis));
    }

    /** Stops a system screen a failed step left over the app (Android's Save screen): the Back key is not used. */
    public static void forceStop(String androidPackage) {
        adb("shell", "am", "force-stop", androidPackage);
    }

    private static byte[] adb(String... args) {
        List<String> cmd = new ArrayList<>(List.of(testBase.LocalSetup.adbCommand(), "-s", System.getProperty("udid", "emulator-5554")));
        cmd.addAll(List.of(args));
        try {
            Process p = new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            byte[] out = p.getInputStream().readAllBytes();
            if (!p.waitFor(60, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                throw new IllegalStateException("adb did not finish in 60 s: " + String.join(" ", args));
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException("adb could not be run: " + String.join(" ", args), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while adb ran: " + String.join(" ", args), e);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  READING A FILE
    // ═══════════════════════════════════════════════════════

    /** Reads an .xlsx, a .zip holding an .xlsx (Health) or a .pdf; fails naming the file when it is none of them. */
    public static Content read(Path file) {
        String name = file.getFileName().toString();
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file.toAbsolutePath(), e);
        }
        if (bytes.length > 4 && bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D' && bytes[3] == 'F') return readPdf(name, bytes);
        Map<String, byte[]> entries = unzip(bytes, name);
        if (entries.containsKey("xl/workbook.xml")) return new Content(name, "xlsx", readSheets(entries, name), null, 0);
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            if (e.getKey().toLowerCase().endsWith(".xlsx")) {
                Map<String, byte[]> inner = unzip(e.getValue(), name + "!" + e.getKey());
                return new Content(name, "zip with " + e.getKey(), readSheets(inner, name + "!" + e.getKey()), null, 0);
            }
        }
        throw new IllegalStateException(name + " is neither a PDF, an Excel file nor a .zip holding one: it holds " + entries.keySet());
    }

    private static Content readPdf(String name, byte[] bytes) {
        try {
            PdfReader reader = new PdfReader(bytes);
            StringBuilder text = new StringBuilder();
            int pages = reader.getNumberOfPages();
            for (int i = 1; i <= pages; i++) text.append(PdfTextExtractor.getTextFromPage(reader, i)).append('\n');
            reader.close();
            return new Content(name, "pdf", List.of(), text.toString(), pages);
        } catch (IOException e) {
            throw new UncheckedIOException(name + " starts like a PDF but could not be read as one", e);
        }
    }

    private static Map<String, byte[]> unzip(byte[] bytes, String what) {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) {
                if (!e.isDirectory()) entries.put(e.getName(), readAll(zip));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(what + " could not be opened as a zip/Excel file", e);
        }
        if (entries.isEmpty()) throw new IllegalStateException(what + " is not a zip/Excel file (no entries)");
        return entries;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        in.transferTo(out);
        return out.toByteArray();
    }

    private static final Pattern SHEET = Pattern.compile("<sheet\\b[^>]*?name=\"([^\"]*)\"[^>]*?r:id=\"([^\"]*)\"");
    private static final Pattern REL = Pattern.compile("<Relationship\\b[^>]*?Id=\"([^\"]*)\"[^>]*?Target=\"([^\"]*)\"");
    private static final Pattern REL_REVERSED = Pattern.compile("<Relationship\\b[^>]*?Target=\"([^\"]*)\"[^>]*?Id=\"([^\"]*)\"");
    private static final Pattern SI = Pattern.compile("<si>(.*?)</si>", Pattern.DOTALL);
    private static final Pattern ROW = Pattern.compile("<row\\b[^>]*>(.*?)</row>", Pattern.DOTALL);
    private static final Pattern CELL = Pattern.compile("<c\\b([^>]*?)(?:/>|>(.*?)</c>)", Pattern.DOTALL);
    private static final Pattern REF = Pattern.compile("r=\"([A-Z]+)\\d+\"");
    private static final Pattern TYPE = Pattern.compile("t=\"(\\w+)\"");
    private static final Pattern VALUE = Pattern.compile("<v>(.*?)</v>", Pattern.DOTALL);
    private static final Pattern TAG = Pattern.compile("<[^>]+>");

    private static List<Sheet> readSheets(Map<String, byte[]> entries, String what) {
        String workbook = text(entries, "xl/workbook.xml", what);
        Map<String, String> targets = new LinkedHashMap<>();
        String rels = text(entries, "xl/_rels/workbook.xml.rels", what);
        Matcher r = REL.matcher(rels);
        while (r.find()) targets.put(r.group(1), r.group(2));
        Matcher rr = REL_REVERSED.matcher(rels);
        while (rr.find()) targets.putIfAbsent(rr.group(2), rr.group(1));
        List<String> shared = new ArrayList<>();
        if (entries.containsKey("xl/sharedStrings.xml")) {
            Matcher si = SI.matcher(text(entries, "xl/sharedStrings.xml", what));
            while (si.find()) shared.add(unescape(TAG.matcher(si.group(1)).replaceAll("")));
        }
        List<Sheet> sheets = new ArrayList<>();
        Matcher s = SHEET.matcher(workbook);
        while (s.find()) {
            String target = targets.get(s.group(2));
            if (target == null) throw new IllegalStateException(what + ": sheet \"" + s.group(1) + "\" has no part in workbook.xml.rels");
            String part = target.startsWith("/") ? target.substring(1) : "xl/" + target;
            sheets.add(new Sheet(unescape(s.group(1)), rows(text(entries, part, what), shared)));
        }
        if (sheets.isEmpty()) throw new IllegalStateException(what + " is an Excel file with no sheet");
        return sheets;
    }

    private static List<List<String>> rows(String sheetXml, List<String> shared) {
        List<List<String>> rows = new ArrayList<>();
        Matcher row = ROW.matcher(sheetXml);
        while (row.find()) {
            List<String> cells = new ArrayList<>();
            Matcher c = CELL.matcher(row.group(1));
            while (c.find()) {
                String attrs = c.group(1), body = c.group(2) == null ? "" : c.group(2);
                Matcher ref = REF.matcher(attrs);
                int column = ref.find() ? columnIndex(ref.group(1)) : cells.size();
                while (cells.size() < column) cells.add("");
                Matcher type = TYPE.matcher(attrs);
                String t = type.find() ? type.group(1) : "";
                Matcher v = VALUE.matcher(body);
                String value;
                if ("s".equals(t)) value = v.find() ? shared.get(Integer.parseInt(v.group(1).trim())) : "";
                else if ("inlineStr".equals(t)) value = unescape(TAG.matcher(body).replaceAll(""));
                else value = v.find() ? unescape(v.group(1)) : "";
                cells.add(value);
            }
            rows.add(cells);
        }
        return rows;
    }

    private static int columnIndex(String letters) {
        int n = 0;
        for (char ch : letters.toCharArray()) n = n * 26 + (ch - 'A' + 1);
        return n - 1;
    }

    private static String text(Map<String, byte[]> entries, String part, String what) {
        byte[] b = entries.get(part);
        if (b == null) throw new IllegalStateException(what + " has no " + part + " (parts: " + entries.keySet() + ")");
        return new String(b, StandardCharsets.UTF_8);
    }

    private static String unescape(String s) {
        return s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&");
    }
}
