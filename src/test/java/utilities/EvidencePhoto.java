package utilities;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;

import testBase.LocalSetup;

/**
 * A camera photo for a Control Plan evidence upload. The customer app refuses screenshots and edited images ("Invalid
 * Image - Screenshots and edited images are not allowed. Please use a photo taken with the camera.") and, per the user,
 * photos older than 3 hours. So every upload gets a fresh JPEG carrying a camera's EXIF (make, model, the time it was
 * taken = now), copied to the emulator's DCIM/Camera and added to its media store. Android's photo picker names the tile
 * "Photo taken on <that time>", which is how the upload finds this very photo.
 */
public final class EvidencePhoto {

    private static final DateTimeFormatter EXIF_TIME = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss");
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter PICKER_TIME = DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm:ss", Locale.ENGLISH);

    public record Photo(String deviceFile, LocalDateTime takenAt) {
        /** The photo picker tile's description up to the seconds ("Photo taken on Nov 11, 2026, 9:03:31"); a narrow no-break space and AM/PM follow. */
        public String pickerTile() {
            return "Photo taken on " + takenAt.format(PICKER_TIME);
        }
    }

    private EvidencePhoto() {
    }

    private static Photo runPhoto;
    private static String runDocument;

    /**
     * The run's evidence photo, copied once early in the run: Android's photo picker takes ~15 s to list a photo copied a
     * moment ago, and one copied minutes before is there at once. A new one is made after 2 hours (the app takes photos of
     * the last 3 hours only).
     */
    public static synchronized Photo forThisRun(java.util.function.Supplier<BufferedImage> image) {
        if (runPhoto == null || runPhoto.takenAt().isBefore(LocalDateTime.now().minusHours(2))) runPhoto = push(image.get());
        return runPhoto;
    }

    /** The run's evidence document, copied once early in the run (it stays first in the file picker's Recent). */
    public static synchronized String documentForThisRun() {
        if (runDocument == null) runDocument = pushDocument();
        return runDocument;
    }

    /** Makes the photo from the image (the HMI screen at that moment), copies it to the emulator and waits until the media store lists it. */
    public static Photo push(BufferedImage image) {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        String name = "IMG_" + now.format(FILE_TIME) + ".jpg";
        Path local = Paths.get("target", "evidence", name).toAbsolutePath();
        try {
            Files.createDirectories(local.getParent());
            Files.write(local, jpegWithExif(image, now));
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the evidence photo " + local + ": " + e.getMessage(), e);
        }
        String serial = EmulatorCamera.emulatorSerial();
        String remote = "/sdcard/DCIM/Camera/" + name;
        String adb = LocalSetup.adbExecutable();
        EmulatorCamera.run(List.of(adb, "-s", serial, "shell", "mkdir", "-p", "/sdcard/DCIM/Camera"));
        String pushed = EmulatorCamera.run(List.of(adb, "-s", serial, "push", local.toString(), remote));
        if (!pushed.contains("pushed")) throw new IllegalStateException("adb push of the evidence photo failed: " + pushed);
        EmulatorCamera.run(scanFile(adb, serial, remote));
        // no --where: Windows drops the quotes such a filter needs, so the names are listed and searched here
        Boolean listed = ElementUtils.waitFor("the media store to list " + name, Duration.ofSeconds(15), Duration.ofMillis(500),
                () -> EmulatorCamera.run(List.of(adb, "-s", serial, "shell", "content", "query", "--uri", "content://media/external/images/media",
                        "--projection", "_display_name")).contains("_display_name=" + name) ? Boolean.TRUE : null);
        if (listed == null) throw new IllegalStateException("The emulator's media store did not list the evidence photo " + remote + " within 15 s");
        System.out.println("[App] evidence photo " + remote + " taken at " + now);
        return new Photo(remote, now);
    }

    /**
     * A fresh one-page PDF for a Control Plan evidence that asks for documents, copied to the emulator's Download folder
     * and added to its media store. Android's file picker opens on Recent, where only recently added files are listed:
     * a file copied for this upload is at its top, so nothing has to be scrolled. Returns the file name.
     */
    public static String pushDocument() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        String name = "evidence_" + now.format(FILE_TIME) + ".pdf";
        Path local = Paths.get("target", "evidence", name).toAbsolutePath();
        String pdf = "%PDF-1.4\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
                + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 200 200]>>endobj\n% APMS automation evidence " + now + "\ntrailer<</Root 1 0 R>>\n%%EOF\n";
        try {
            Files.createDirectories(local.getParent());
            Files.write(local, pdf.getBytes(StandardCharsets.US_ASCII));
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the evidence document " + local + ": " + e.getMessage(), e);
        }
        String serial = EmulatorCamera.emulatorSerial();
        String remote = "/sdcard/Download/" + name;
        String adb = LocalSetup.adbExecutable();
        String pushed = EmulatorCamera.run(List.of(adb, "-s", serial, "push", local.toString(), remote));
        if (!pushed.contains("pushed")) throw new IllegalStateException("adb push of the evidence document failed: " + pushed);
        List<String> scan = scanFile(adb, serial, remote);
        EmulatorCamera.run(scan);
        // the Downloads collection only (the whole file table is slow to list); the scan is asked again once if it lags
        long askedAgainAfter = System.currentTimeMillis() + 10_000;
        boolean[] askedAgain = {false};
        Boolean listed = ElementUtils.waitFor("the media store to list " + name, Duration.ofSeconds(30), Duration.ofMillis(700), () -> {
            if (!askedAgain[0] && System.currentTimeMillis() > askedAgainAfter) {
                EmulatorCamera.run(scan);
                askedAgain[0] = true;
            }
            return EmulatorCamera.run(List.of(adb, "-s", serial, "shell", "content", "query", "--uri", "content://media/external/downloads",
                    "--projection", "_display_name")).contains("_display_name=" + name) ? Boolean.TRUE : null;
        });
        if (listed == null) throw new IllegalStateException("The emulator's media store did not list the evidence document " + remote + " within 30 s");
        System.out.println("[App] evidence document " + remote);
        return name;
    }

    /**
     * MediaProvider's own scan of one file: it returns once the file is in the media store (the MEDIA_SCANNER_SCAN_FILE
     * broadcast used before is only a hint on Android 10+). The long waits of runs 48/50 (2026-11-17) were not the media
     * store but EmulatorCamera.run reading the query's output only after the command ended - see there.
     */
    private static List<String> scanFile(String adb, String serial, String remote) {
        return List.of(adb, "-s", serial, "shell", "content", "call", "--uri", "content://media", "--method", "scan_file", "--arg", remote);
    }

    /** The image as a JPEG whose first segment is an EXIF block like a phone camera writes (no JFIF header). */
    static byte[] jpegWithExif(BufferedImage image, LocalDateTime takenAt) throws IOException {
        BufferedImage rgb = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        rgb.getGraphics().drawImage(image, 0, 0, null);
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        if (!ImageIO.write(rgb, "jpg", jpeg)) throw new IOException("No JPEG writer");
        byte[] plain = jpeg.toByteArray();
        int rest = 2;
        if ((plain[2] & 0xff) == 0xff && (plain[3] & 0xff) == 0xe0) {
            rest = 4 + (((plain[4] & 0xff) << 8) | (plain[5] & 0xff));
        }
        byte[] tiff = tiff(takenAt.format(EXIF_TIME));
        byte[] exif = "Exif\0\0".getBytes(StandardCharsets.ISO_8859_1);
        int length = 2 + exif.length + tiff.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xff);
        out.write(0xd8);
        out.write(0xff);
        out.write(0xe1);
        out.write(length >> 8);
        out.write(length & 0xff);
        out.write(exif);
        out.write(tiff);
        out.write(plain, rest, plain.length - rest);
        return out.toByteArray();
    }

    private record Entry(int tag, int type, int count, byte[] value) {
    }

    private static final int ASCII = 2, SHORT = 3, LONG = 4, RATIONAL = 5;

    private static Entry ascii(int tag, String text) {
        byte[] bytes = (text + "\0").getBytes(StandardCharsets.ISO_8859_1);
        return new Entry(tag, ASCII, bytes.length, bytes);
    }

    private static Entry rational(int tag, int numerator, int denominator) {
        return new Entry(tag, RATIONAL, 1, ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putInt(numerator).putInt(denominator).array());
    }

    private static Entry shortValue(int tag, int value) {
        return new Entry(tag, SHORT, 1, ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) value).array());
    }

    private static Entry longValue(int tag, int value) {
        return new Entry(tag, LONG, 1, ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array());
    }

    /** A little-endian TIFF block: IFD0 (Make, Model, Software, DateTime, the Exif IFD's place) and the Exif IFD. */
    private static byte[] tiff(String time) {
        List<Entry> exifIfd = List.of(rational(0x829A, 1, 120), rational(0x829D, 18, 10), shortValue(0x8827, 100),
                ascii(0x9003, time), ascii(0x9004, time), rational(0x920A, 430, 100));
        List<Entry> ifd0 = new ArrayList<>(List.of(ascii(0x010F, "Google"), ascii(0x0110, "Pixel 5"), ascii(0x0131, "HDR+ 1.0"),
                ascii(0x0132, time), longValue(0x8769, 0)));
        int ifd0Length = ifd(ifd0, 8).length;
        ifd0.set(4, longValue(0x8769, 8 + ifd0Length));
        byte[] first = ifd(ifd0, 8);
        byte[] second = ifd(exifIfd, 8 + first.length);
        ByteBuffer out = ByteBuffer.allocate(8 + first.length + second.length).order(ByteOrder.LITTLE_ENDIAN);
        out.put((byte) 'I').put((byte) 'I').putShort((short) 42).putInt(8).put(first).put(second);
        return out.array();
    }

    /** One IFD placed at {@code start}: its entries, a zero "next IFD", then the values longer than four bytes. */
    private static byte[] ifd(List<Entry> entries, int start) {
        int header = 2 + entries.size() * 12 + 4;
        ByteBuffer table = ByteBuffer.allocate(header).order(ByteOrder.LITTLE_ENDIAN);
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        table.putShort((short) entries.size());
        for (Entry e : entries) {
            table.putShort((short) e.tag()).putShort((short) e.type()).putInt(e.count());
            if (e.value().length <= 4) {
                byte[] inline = new byte[4];
                System.arraycopy(e.value(), 0, inline, 0, e.value().length);
                table.put(inline);
            } else {
                table.putInt(start + header + data.size());
                data.write(e.value(), 0, e.value().length);
                if (data.size() % 2 == 1) data.write(0);
            }
        }
        table.putInt(0);
        ByteBuffer out = ByteBuffer.allocate(header + data.size());
        out.put(table.array()).put(data.toByteArray());
        return out.array();
    }
}
