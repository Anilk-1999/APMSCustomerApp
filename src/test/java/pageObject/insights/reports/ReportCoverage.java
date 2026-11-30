package pageObject.insights.reports;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pageObject.insights.reports.ReportsPage.Category;
import pageObject.insights.reports.ReportsPage.Download;
import pageObject.insights.reports.ReportsPage.Message;
import pageObject.insights.reports.ReportsPage.Share;
import utilities.ReportFiles;
import utilities.ReportFiles.Content;

/**
 * Runs every report of the Categories tab: each category's popup, each sub category it offers, and for each the
 * popup's Share, Download and Email over the longest preset range. A Machine report is run for the HMI's machine; a
 * Product or Operator report for the first one of its list (as the list shows without scrolling) whose report has
 * data, and the same for Health. What happened is kept per report, and the checks below list every report that
 * missed, for one assertion each.
 */
public final class ReportCoverage {

    /** What one report run did. {@code tried} names the choices whose download said there was no data. */
    public record Run(String category, String popupTitle, String subCategory, String entityKind, String entity, String health,
                      String rangeChip, String range, List<String> buttons, Download download, Path file, Content content,
                      String fileError, Share share, Message email, List<String> tried) {

        public String label() {
            StringBuilder s = new StringBuilder(category);
            if (subCategory != null) s.append(" > ").append(subCategory);
            if (entity != null) s.append(" > ").append(entity);
            if (health != null) s.append(" > ").append(health);
            return s.toString();
        }
    }

    /** A category as its popup showed it: the sub categories it offered and its buttons. */
    public record Opened(String category, String popupTitle, boolean hasSubCategory, List<String> subCategories, List<String> buttons) {
    }

    private static final DateTimeFormatter SHOWN = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
    private static final Pattern RANGE = Pattern.compile("(\\d{2} [A-Z][a-z]{2} \\d{2}) \\d{2}:\\d{2} to (\\d{2} [A-Z][a-z]{2} \\d{2}) \\d{2}:\\d{2}");
    /** The time stamp the app puts at the end of a file name: _yyyyMMddHHmmss, and App Usage _yyyyMMdd_HHmmss. */
    private static final Pattern STAMP = Pattern.compile("_(\\d{14}|\\d{8}_\\d{6})$");

    /** The popups this run has opened, kept for the run: the second scenario needs not open them again. */
    private static final Map<String, Opened> OPENED = new LinkedHashMap<>();

    private final ReportsPage page;
    private final List<Run> runs = new ArrayList<>();
    private final List<Opened> opened = new ArrayList<>();

    public ReportCoverage(ReportsPage page) {
        this.page = page;
    }

    public List<Run> runs() {
        return runs;
    }

    public List<Opened> opened() {
        return opened;
    }

    // ═══════════════════════════════════════════════════════
    //  RUNNING
    // ═══════════════════════════════════════════════════════

    /**
     * Every category whose popup has a Sub Category: each sub category in turn, Download, Share and Email. A popup
     * without a Sub Category is closed again and kept for {@link #runWithoutSubCategory}.
     */
    public void runWithSubCategories(List<Category> categories, String machine) {
        for (Category category : categories) {
            Opened known = OPENED.get(category.name());
            if (known != null && !known.hasSubCategory()) {
                opened.add(known);
                continue;
            }
            page.openCategory(category);
            String title = page.popupTitle();
            boolean hasSub = page.hasSubCategoryField();
            if (!hasSub) {
                remember(new Opened(category.name(), title, false, List.of(), page.actionButtons()));
                page.closePopup();
                continue;
            }
            List<String> subs = page.subCategories();
            remember(new Opened(category.name(), title, true, subs, page.actionButtons()));
            for (String sub : subs) {
                if (!sub.equals(page.subCategory())) page.pickSubCategory(sub);
                runs.add(runOne(category.name(), title, sub, machine, true));
            }
            page.closePopup();
        }
    }

    /**
     * Every category whose popup has no Sub Category (App Usage, MIS today): Download and Share, Email where offered, over
     * the range the popup opens with.
     */
    public void runWithoutSubCategory(List<Category> categories) {
        for (Category category : categories) {
            Opened known = OPENED.get(category.name());
            if (known != null && known.hasSubCategory()) {
                opened.add(known);
                continue;
            }
            page.openCategory(category);
            String title = page.popupTitle();
            if (page.hasSubCategoryField()) {
                remember(new Opened(category.name(), title, true, page.subCategories(), page.actionButtons()));
                page.closePopup();
                continue;
            }
            remember(new Opened(category.name(), title, false, List.of(), page.actionButtons()));
            runs.add(runOne(category.name(), title, null, null, false));
            page.closePopup();
        }
    }

    private void remember(Opened o) {
        OPENED.put(o.category(), o);
        opened.add(o);
    }

    /**
     * One report: its machine / product / operator and health, its range - the longest preset, or with {@code longRange}
     * false the range the popup opens with (App Usage: today, MIS: yesterday; App Usage over 3 months answers "Failed to
     * fetch app usage report." after a minute, 2026-11-23) - then Download, Share and Email.
     */
    private Run runOne(String category, String title, String sub, String machine, boolean longRange) {
        // the popup draws itself again after a pick, and the field of a Machine / Product / Operator report comes once its
        // list has loaded
        page.range();
        String kind = sub == null ? page.entityKind() : page.awaitEntityFieldFor(sub);
        List<String> entities = new ArrayList<>();
        if (kind != null) {
            if (kind.equals("Machine") && machine != null) entities.add(machine);
            else entities.addAll(page.entityOptionsOnFirstScreen());
            if (entities.isEmpty()) throw new IllegalStateException(category + " > " + sub + ": the " + kind + " dropdown offers nothing to pick");
        } else {
            entities.add(null);
        }
        List<String> tried = new ArrayList<>();
        for (int e = 0; e < entities.size(); e++) {
            String entity = entities.get(e);
            if (entity != null && !entity.equals(page.entity())) {
                page.pickEntity(entity);
                // the popup draws itself again: a Health field (Health Parameters) shows once its range tile is back
                page.range();
            }
            List<String> healths = new ArrayList<>();
            if (page.hasHealthField()) healths.addAll(page.healthOptionsOnFirstScreen());
            if (healths.isEmpty()) healths.add(null);
            for (int h = 0; h < healths.size(); h++) {
                String health = healths.get(h);
                if (health != null && !health.equals(page.health())) page.pickHealth(health);
                String chip = "as the popup opened";
                String range;
                if (longRange) {
                    ReportsPage.PresetRange picked = page.pickLongestPresetRange();
                    chip = picked.label();
                    range = picked.range();
                } else {
                    range = page.range();
                }
                Download download = page.download();
                boolean noData = download.savedAs() == null && download.message().kind().equals("failed");
                boolean lastChoice = e == entities.size() - 1 && h == healths.size() - 1;
                if (noData && !lastChoice) {
                    tried.add((entity == null ? "" : entity) + (health == null ? "" : " / " + health) + ": " + download.message());
                    System.out.println("[Report] " + category + " > " + sub + " - no data for " + tried.get(tried.size() - 1) + ", the next one is tried");
                    continue;
                }
                Path file = null;
                Content content = null;
                String fileError = null;
                if (download.savedAs() != null) {
                    try {
                        if (download.phoneFile() == null) {
                            throw new IllegalStateException("the Save screen showed \"" + download.savedAs() + "\" but the phone's Download folder did not gain exactly one file by that name");
                        }
                        file = ReportFiles.pullAdded(download.phoneFile());
                        content = ReportFiles.read(file);
                        attach(category, sub, file);
                    } catch (RuntimeException ex) {
                        fileError = ex.getMessage();
                    }
                }
                Share share = page.share();
                Message email = page.actionButtons().contains("Email") ? page.email() : null;
                Run run = new Run(category, title, sub, kind, entity, health, chip, range, page.actionButtons(), download, file, content,
                        fileError, share, email, tried);
                System.out.println("[Report] " + run.label() + " | " + range + " | download " + download.message() + " -> "
                        + (content == null ? (fileError == null ? "no file" : fileError) : content.summary()) + " | share "
                        + (share.message() == Message.NONE ? share.headline() + " " + share.fileName() : share.message()) + " | email " + email);
                return run;
            }
        }
        throw new IllegalStateException(category + " > " + sub + ": no choice was run (" + entities + ")");
    }

    private static void attach(String category, String sub, Path file) {
        try {
            io.qameta.allure.Allure.addAttachment(category + (sub == null ? "" : " - " + sub) + ": " + file.getFileName(),
                    "application/octet-stream", java.nio.file.Files.newInputStream(file), file.getFileName().toString().replaceAll(".*\\.", ""));
        } catch (java.io.IOException | RuntimeException ex) {
            System.out.println("[Report] could not attach " + file + " to the report: " + ex.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKS - each returns one line per report that missed
    // ═══════════════════════════════════════════════════════

    /** Categories on the tab that this run neither ran nor knows to be of the other kind. */
    public List<String> categoriesNotOpened(List<Category> categories) {
        List<String> missed = new ArrayList<>();
        for (Category c : categories) {
            if (opened.stream().noneMatch(o -> o.category().equals(c.name()))) missed.add(c.name());
        }
        return missed;
    }

    /** Sub categories a popup offered that have no run. */
    public List<String> subCategoriesNotRun() {
        List<String> missed = new ArrayList<>();
        for (Opened o : opened) {
            for (String sub : o.subCategories()) {
                if (runs.stream().noneMatch(r -> r.category().equals(o.category()) && sub.equals(r.subCategory()))) missed.add(o.category() + " > " + sub);
            }
        }
        return missed;
    }

    /** Popups of the given kind without the button. */
    public List<String> popupsWithoutButton(String button, boolean withSubCategory) {
        List<String> missed = new ArrayList<>();
        for (Opened o : opened) {
            if (o.hasSubCategory() == withSubCategory && !o.buttons().contains(button)) missed.add(o.popupTitle() + " shows only " + o.buttons());
        }
        return missed;
    }

    public List<Opened> openedOfKind(boolean withSubCategory) {
        return opened.stream().filter(o -> o.hasSubCategory() == withSubCategory).toList();
    }

    public List<String> downloadMessageProblems(String expectedTitle, String expectedText) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            Message m = r.download().message();
            if (isNoData(r)) continue;
            if (r.download().savedAs() == null) {
                missed.add(r.label() + " (" + r.range() + "): Download opened no Save screen; the app said " + m + tried(r));
            } else if (!m.title().equals(expectedTitle) || !m.text().equals(expectedText)) {
                missed.add(r.label() + ": after SAVE the app said " + m + ", expected \"" + expectedTitle + " / " + expectedText + "\"");
            }
        }
        return missed;
    }

    /** What the app says to every action on a report that has no data in its range. */
    public static final String NO_DATA = "No data Available";

    /** A report whose Download answered "No data Available" for every choice tried: there was no file to check. */
    private static boolean isNoData(Run r) {
        return r.download().savedAs() == null && r.download().message().text().equals(NO_DATA);
    }

    /** The reports that had no data in their range (data removed on stage, user 2026-11-23), for the run log and the report. */
    public List<String> reportsWithoutData() {
        List<String> none = new ArrayList<>();
        for (Run r : runs) if (isNoData(r)) none.add(r.label() + " (" + r.range() + ")" + tried(r));
        return none;
    }

    /** How many reports saved a file: a run in which none did checked no file at all. */
    public int reportsSaved() {
        return (int) runs.stream().filter(r -> r.download().savedAs() != null).count();
    }

    /** A report without data must say so to Share and Email as well, and open neither the Save screen nor the share sheet. */
    public List<String> noDataProblems(String expectedText) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            if (!isNoData(r)) continue;
            Share s = r.share();
            if (s.message() == Message.NONE || !s.message().text().equals(expectedText)) {
                missed.add(r.label() + ": Download said \"" + expectedText + "\" but Share " + (s.message() == Message.NONE ? "opened the share sheet with \"" + s.fileName() + "\"" : "said " + s.message()));
            }
            Message e = r.email();
            if (e != null && !e.text().equals(expectedText)) {
                missed.add(r.label() + ": Download said \"" + expectedText + "\" but Email said " + e);
            }
        }
        return missed;
    }

    /** The files' "Generated By" against the signed-in user exactly as Account Preferences writes the name. */
    public List<String> generatedByProblems(String user) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            Content c = r.content();
            if (c == null || "pdf".equals(c.kind())) continue;
            String by = c.info().get("Generated By");
            if (!user.equals(by)) missed.add(r.label() + ": Info sheet \"Generated By\" reads \"" + by + "\", Account Preferences names the signed-in user \"" + user + "\"");
        }
        return missed;
    }

    /**
     * The first report that has a sub category, for its first sub category only: Download, Share and Email over the
     * longest preset range.
     */
    public void runFirstReport(List<Category> categories, String machine) {
        for (Category category : categories) {
            page.openCategory(category);
            if (!page.hasSubCategoryField()) {
                page.closePopup();
                continue;
            }
            String title = page.popupTitle();
            List<String> subs = page.subCategories();
            remember(new Opened(category.name(), title, true, subs, page.actionButtons()));
            if (!subs.get(0).equals(page.subCategory())) page.pickSubCategory(subs.get(0));
            runs.add(runOne(category.name(), title, subs.get(0), machine, true));
            page.closePopup();
            return;
        }
        throw new IllegalStateException("No report category has a Sub Category");
    }

    /** For the reports without a sub category, whose wording differs: the success title and "successfully" in the text. */
    public List<String> downloadSuccessProblems(String expectedTitle) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            Message m = r.download().message();
            if (r.download().savedAs() == null || !m.kind().equals("success") || !m.title().equals(expectedTitle) || !m.text().contains("successfully")) {
                missed.add(r.label() + " (" + r.range() + "): Save screen " + (r.download().savedAs() == null ? "never opened" : "saved \"" + r.download().savedAs() + "\"")
                        + ", the app said " + m + ", expected a \"" + expectedTitle + "\" message saying the file was saved");
            }
        }
        return missed;
    }

    private static String tried(Run r) {
        return r.tried().isEmpty() ? "" : " (no data either for: " + String.join("; ", r.tried()) + ")";
    }

    /** The from and to days of a range as the files write them: "25 Aug 26 08:00 to 24 Nov 26 07:59" -> 2026-08-25, 2026-11-24. */
    static String[] isoDays(String range) {
        Matcher m = RANGE.matcher(range);
        if (!m.find()) throw new IllegalStateException("Not a range: \"" + range + "\"");
        return new String[] {LocalDate.parse(m.group(1), SHOWN).toString(), LocalDate.parse(m.group(2), SHOWN).toString()};
    }

    public List<String> fileNameProblems() {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            if (r.download().savedAs() == null) continue;
            String[] days = isoDays(r.range());
            String expected = days[0] + "_to_" + days[1];
            String name = r.download().savedAs();
            if (!name.contains(expected)) missed.add(r.label() + ": the file \"" + name + "\" does not carry the range " + expected + " (popup range " + r.range() + ")");
            if (!name.matches("(?i).+\\.(xlsx|pdf|zip)")) missed.add(r.label() + ": the file \"" + name + "\" is not .xlsx, .pdf or .zip");
        }
        return missed;
    }

    public List<String> fileContentProblems() {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            if (r.download().savedAs() == null) continue;
            if (r.fileError() != null) {
                missed.add(r.label() + ": the saved file could not be read - " + r.fileError());
                continue;
            }
            Content c = r.content();
            if ("pdf".equals(c.kind())) {
                if (c.pdfPages() < 1 || c.pdfText().isBlank()) missed.add(r.label() + ": " + c.summary() + " - no text");
            } else if (c.firstSheetDataRows() < 1) {
                missed.add(r.label() + ": " + c.summary() + " - its first sheet \"" + c.sheets().get(0).name() + "\" holds no data row under its header");
            }
        }
        return missed;
    }

    /**
     * The Excel files' Info sheet: the sub category, the reporting period of the popup's range, the unit, the signed-in
     * user as "Generated By", and the machine / product / operator / health the report was made for named in the file.
     * A PDF names the unit, and its machine / product / operator.
     */
    public List<String> fileDetailProblems(String unit, String user) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            Content c = r.content();
            if (c == null) continue;
            String text = c.allText();
            if ("pdf".equals(c.kind())) {
                if (!text.contains(unit)) missed.add(r.label() + ": the PDF " + c.fileName() + " does not name the unit \"" + unit + "\"");
            } else {
                Map<String, String> info = c.info();
                if (info.isEmpty()) {
                    missed.add(r.label() + ": " + c.summary() + " - no \"Info\" sheet");
                    continue;
                }
                String[] days = isoDays(r.range());
                String period = info.getOrDefault("Reporting Period", "").replaceAll("\\s+", " ");
                check(missed, r, "Sub-category", r.subCategory() == null ? info.get("Sub-category") : r.subCategory(), info.get("Sub-category"));
                check(missed, r, "Reporting Period", days[0] + " to " + days[1], period);
                // Account Preferences writes the name as it was typed ("Anil kumar m"), the file in capitals ("Anil Kumar M"):
                // an app defect (user, 2026-11-23) checked exactly by its own @appdefect scenario - here the user is checked
                // without the case, so that one defect does not hide the rest of this check
                String by = info.get("Generated By");
                if (by == null || !by.equalsIgnoreCase(user)) missed.add(r.label() + ": Info sheet \"Generated By\" reads \"" + by + "\", expected the signed-in user \"" + user + "\"");
                if (info.containsKey("Unit Name")) check(missed, r, "Unit Name", unit, info.get("Unit Name"));
                if (info.getOrDefault("Report Title", "").isBlank()) missed.add(r.label() + ": Info sheet has no Report Title");
            }
            if (r.entity() != null && !text.contains(r.entity())) missed.add(r.label() + ": " + c.fileName() + " never names the " + r.entityKind() + " \"" + r.entity() + "\" it was made for");
            if (r.health() != null && !text.contains(r.health())) missed.add(r.label() + ": " + c.fileName() + " never names the health \"" + r.health() + "\"");
        }
        return missed;
    }

    private static void check(List<String> missed, Run r, String label, String expected, String actual) {
        if (expected == null || !expected.equals(actual)) missed.add(r.label() + ": Info sheet \"" + label + "\" reads \"" + actual + "\", expected \"" + expected + "\"");
    }

    /** The name a report file keeps from one action to the next: without its extension and its yyyyMMddHHmmss stamp. */
    static String stem(String fileName) {
        String s = fileName.trim();
        int dot = s.lastIndexOf('.');
        if (dot > 0 && s.length() - dot <= 6) s = s.substring(0, dot);
        return STAMP.matcher(s).replaceAll("");
    }

    public List<String> shareProblems(String expectedHeadline) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            if (isNoData(r)) continue;
            Share s = r.share();
            if (s.message() != Message.NONE) {
                missed.add(r.label() + ": Share opened no share sheet; the app said " + s.message());
            } else if (s.headline() != null && !expectedHeadline.equals(s.headline())) {
                // a null headline is Samsung's share sheet, which has none; its file is still checked below
                missed.add(r.label() + ": the share sheet reads \"" + s.headline() + "\", expected \"" + expectedHeadline + "\"");
            } else if (r.download().savedAs() != null && !stem(s.fileName()).equals(stem(r.download().savedAs()))) {
                missed.add(r.label() + ": the share sheet offers \"" + s.fileName() + "\", not the report Download saved (\"" + r.download().savedAs() + "\")");
            }
        }
        return missed;
    }

    public List<String> emailProblems(String expectedTitle, String expectedEnding) {
        List<String> missed = new ArrayList<>();
        for (Run r : runs) {
            if (isNoData(r)) continue;
            Message m = r.email();
            if (m == null) {
                missed.add(r.label() + ": the popup has no Email button " + r.buttons());
                continue;
            }
            String file = m.text().endsWith(expectedEnding) ? m.text().substring(0, m.text().length() - expectedEnding.length()).trim() : null;
            if (!m.kind().equals("success") || !m.title().equals(expectedTitle) || file == null) {
                missed.add(r.label() + ": after Email the app said " + m + ", expected \"" + expectedTitle + " / <file> " + expectedEnding + "\"");
            } else if (r.download().savedAs() != null && !stem(file).equals(stem(r.download().savedAs()))) {
                missed.add(r.label() + ": the email message names \"" + file + "\", not the report Download saved (\"" + r.download().savedAs() + "\")");
            }
        }
        return missed;
    }
}
