package testBase;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

/**
 * Gets this computer and its device ready for a run started straight from a runner class (the IDE's Run on a class in
 * testRunner, or mvn test -Dtest=MachineCreationRunner), doing what run-tests.ps1 does before Maven starts:
 * <ul>
 *   <li>adb from ANDROID_HOME, ANDROID_SDK_ROOT or Android Studio's default SDK folder, else PATH;</li>
 *   <li>the device: -Dudid, else the attached emulator (else phone); with none attached an emulator is started
 *       (APMS_AVD, else an AVD with APMS in its name, else the first) and waited for;</li>
 *   <li>Appium: left alone when something listens on its port, else started (installed with npm first if missing);</li>
 *   <li>the app: the APK (see {@link #apkFile()}) installed when the device does not hold that exact file, as arm64 when
 *       its Flutter is ARM-only; with no APK on this computer the APMS app already on the device is tested;</li>
 *   <li>the device: validated network, Gboard, no heads-up notifications, the upload test files from device-files/.</li>
 * </ul>
 * Runs once per JVM. run-tests.ps1 has done all of it already and passes -DdeviceReady=true.
 */
public final class LocalSetup {

    private static final String APPIUM_VERSION = "2.17.1";
    private static final String UIAUTOMATOR2_VERSION = "4.2.3";
    private static final List<String> APMS_PACKAGES = List.of("com.apms.ai.qa", "com.apms.ai");
    private static final String GBOARD = "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME";
    private static final Set<String> PICTURE_FILES = Set.of("apms-test.png", "health-img-1.jpg", "health-img-2.jpg",
            "health-img-3.jpg", "maintenance-img-1.png", "maintenance-img-2.png", "maintenance-img-3.png");
    /** Production Plan's raw-material size limit: made here, not kept in git. */
    private static final Map<String, Long> PADDED_PDFS = Map.of(
            "pp-rm-1mb.pdf", 1_048_576L, "pp-rm-25mb.pdf", 26_214_400L, "pp-rm-26mb.pdf", 27_262_976L);
    private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase().contains("win");

    private static boolean done;
    private static String adb;

    private LocalSetup() {
    }

    public static synchronized void prepare() {
        if (done) return;
        done = true;
        if (Boolean.getBoolean("deviceReady")) return;
        long started = System.nanoTime();
        adb = findAdb();
        String udid = chooseDevice();
        System.setProperty("udid", udid);
        ensureAppium();
        String appPackage = ensureApp(udid);
        if (System.getProperty("appPackage") == null || System.getProperty("appPackage").isBlank()) {
            System.setProperty("appPackage", appPackage);
        }
        closeNotRespondingDialog(udid);
        ensureNetwork(udid);
        ensureKeyboard(udid);
        adb(udid, 20, "shell", "settings", "put", "global", "heads_up_notifications_enabled", "0");
        syncUploadFiles(udid);
        log("ready: " + udid + ", " + appPackage + " (" + (System.nanoTime() - started) / 1_000_000 + " ms)");
    }

    /** The APK under test: -Dapp, else APMS_APP, else ~/ApkFiles/ApmsCustomer.apk, else the newest .apk there; null when none. */
    public static Path apkFile() {
        for (String candidate : new String[] { System.getProperty("app"), System.getenv("APMS_APP") }) {
            if (candidate != null && !candidate.isBlank()) {
                Path given = Paths.get(candidate.trim());
                return Files.isRegularFile(given) ? given : null;
            }
        }
        Path folder = Paths.get(System.getProperty("user.home"), "ApkFiles");
        Path usual = folder.resolve("ApmsCustomer.apk");
        if (Files.isRegularFile(usual)) return usual;
        if (!Files.isDirectory(folder)) return null;
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".apk"))
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified())).orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    // ── adb ──────────────────────────────────────────────────────────────────────

    /** adb on this computer (the SDK's, else the one on PATH), for code outside the session that shells out to it. */
    public static synchronized String adbCommand() {
        if (adb == null) adb = findAdb();
        return adb;
    }

    private static List<Path> sdkRoots() {
        List<Path> roots = new ArrayList<>();
        for (String env : new String[] { "ANDROID_HOME", "ANDROID_SDK_ROOT" }) {
            String value = System.getenv(env);
            if (value != null && !value.isBlank()) roots.add(Paths.get(value.trim()));
        }
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null) roots.add(Paths.get(localAppData, "Android", "Sdk"));
        roots.add(Paths.get(System.getProperty("user.home"), "Library", "Android", "sdk"));
        roots.add(Paths.get(System.getProperty("user.home"), "Android", "Sdk"));
        return roots;
    }

    private static Path sdkRoot() {
        for (Path root : sdkRoots()) {
            if (Files.isRegularFile(root.resolve("platform-tools").resolve(WINDOWS ? "adb.exe" : "adb"))) return root;
        }
        return null;
    }

    /** adb from the Android SDK on this computer (or the one on PATH), for helpers outside the bootstrap. */
    public static synchronized String adbExecutable() {
        if (adb == null) adb = findAdb();
        return adb;
    }

    /** The SDK's emulator folder, or null when there is no SDK. */
    public static Path emulatorFolder() {
        Path root = sdkRoot();
        return root == null ? null : root.resolve("emulator");
    }

    private static String findAdb() {
        Path root = sdkRoot();
        if (root != null) return root.resolve("platform-tools").resolve(WINDOWS ? "adb.exe" : "adb").toString();
        if (run(List.of("adb", "version"), 20).contains("Android Debug Bridge")) return "adb";
        throw new IllegalStateException("No Android SDK (adb) on this computer: install Android Studio, or set ANDROID_HOME"
                + " to the SDK folder.");
    }

    private static String adb(String udid, int timeoutSecs, String... args) {
        List<String> command = new ArrayList<>(List.of(adb, "-s", udid));
        command.addAll(Arrays.asList(args));
        return run(command, timeoutSecs);
    }

    // ── device ───────────────────────────────────────────────────────────────────

    private static List<String> attachedDevices() {
        List<String> devices = new ArrayList<>();
        for (String line : run(List.of(adb, "devices"), 30).split("\\R")) {
            Matcher m = Pattern.compile("^(\\S+)\\s+device\\s*$").matcher(line.trim());
            if (m.find()) devices.add(m.group(1));
        }
        return devices;
    }

    /**
     * The attached devices that run Android. The machine's Linux HMI is on adb too during the HMI flows; it answers
     * no Android build property, so it is never taken for the customer app's phone (2026-11-12: with the emulator shut
     * down, the HMI was chosen and the APK install was tried on it).
     */
    private static List<String> androidDevices() {
        List<String> android = new ArrayList<>();
        for (String device : attachedDevices()) {
            if (adb(device, 15, "shell", "getprop", "ro.build.version.sdk").trim().matches("\\d+")) android.add(device);
        }
        return android;
    }

    private static String chooseDevice() {
        String given = System.getProperty("udid");
        if (given != null && !given.isBlank()) return given.trim();
        List<String> devices = androidDevices();
        if (devices.isEmpty()) {
            startEmulator();
            devices = androidDevices();
        }
        if (devices.isEmpty()) {
            throw new IllegalStateException("No Android device is attached and no emulator could be started. Create one in"
                    + " Android Studio's Device Manager (a Google APIs or Google Play image, e.g. Android 15) or plug in a"
                    + " phone with USB debugging.");
        }
        String chosen = devices.stream().filter(d -> d.startsWith("emulator-")).findFirst().orElse(devices.get(0));
        log(devices.size() > 1 ? devices.size() + " devices attached " + devices + " - using " + chosen + " (choose with -Dudid)"
                : "device: " + chosen);
        return chosen;
    }

    private static void startEmulator() {
        Path root = sdkRoot();
        Path emulator = root == null ? null : root.resolve("emulator").resolve(WINDOWS ? "emulator.exe" : "emulator");
        if (emulator == null || !Files.isRegularFile(emulator)) return;
        List<String> avds = Arrays.stream(run(List.of(emulator.toString(), "-list-avds"), 60).split("\\R"))
                .map(String::trim).filter(s -> !s.isEmpty() && !s.matches("^(INFO|WARNING|ERROR)\\b.*"))
                .collect(Collectors.toList());
        if (avds.isEmpty()) return;
        String wanted = System.getenv("APMS_AVD");
        // the newest APMS AVD: the highest number at the end of its name (APMS_Automation_35, Android 15, runs the QA
        // build; the older APMS_Automation, Android 11, cannot - 2026-11-12 it was picked for coming first by name)
        String name = wanted != null && avds.contains(wanted.trim()) ? wanted.trim()
                : avds.stream().filter(a -> a.contains("APMS"))
                        .max(java.util.Comparator.comparingInt(a -> a.matches(".*_(\\d+)$") ? Integer.parseInt(a.replaceAll(".*_(\\d+)$", "$1")) : 0))
                        .orElse(avds.get(0));
        log("no device attached - starting the emulator " + name + " (cold boot, a few minutes)");
        try {
            // Cold boot with Google's DNS: a snapshot carries an aged process, and the emulator's own Wi-Fi DNS can be dead.
            // The back camera shows the virtual scene: the HMI's approval QR is put on its wall for the app's QR Scan.
            new ProcessBuilder(emulator.toString(), "-avd", name, "-no-snapshot-load", "-dns-server", "8.8.8.8,8.8.4.4",
                    "-camera-back", "virtualscene")
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the emulator " + name + ": " + e.getMessage(), e);
        }
        long deadline = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(6);
        while (System.currentTimeMillis() < deadline) {
            pause(5000);
            String device = attachedDevices().stream().filter(d -> d.startsWith("emulator-")).findFirst().orElse(null);
            if (device != null && adb(device, 20, "shell", "getprop", "sys.boot_completed").trim().equals("1")) {
                log(name + " is up as " + device);
                // The launcher and System UI are still starting right after boot: wait until a window has the focus.
                String booted = device;
                utilities.ElementUtils.waitFor("the emulator's first window", java.time.Duration.ofSeconds(60), java.time.Duration.ofSeconds(1),
                        () -> adb(booted, 20, "shell", "dumpsys window | grep mCurrentFocus").contains("Window{") ? Boolean.TRUE : null);
                return;
            }
        }
        throw new IllegalStateException("The emulator " + name + " did not finish booting in 6 minutes.");
    }

    // ── Appium ───────────────────────────────────────────────────────────────────

    private static int appiumPort() {
        String port = System.getProperty("appiumPort");
        return port == null || port.isBlank() ? 4723 : Integer.parseInt(port.trim());
    }

    private static boolean listening(int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", port), 500);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static List<String> npm(String... args) {
        List<String> command = new ArrayList<>(WINDOWS ? List.of("cmd", "/c", "npm") : List.of("npm"));
        command.addAll(Arrays.asList(args));
        return command;
    }

    private static Path appiumMain() {
        String appData = System.getenv("APPDATA");
        if (appData != null) {
            Path usual = Paths.get(appData, "npm", "node_modules", "appium", "index.js");
            if (Files.isRegularFile(usual)) return usual;
        }
        String globalRoot = run(npm("root", "-g"), 60).trim();
        if (!globalRoot.isEmpty()) {
            Path main = Paths.get(globalRoot.split("\\R")[0].trim(), "appium", "index.js");
            if (Files.isRegularFile(main)) return main;
        }
        return null;
    }

    private static void ensureAppium() {
        int port = appiumPort();
        if (listening(port)) return;
        if (!run(List.of("node", "--version"), 20).trim().startsWith("v")) {
            throw new IllegalStateException("Appium is not running and Node.js is not installed. Install the Node.js LTS from"
                    + " https://nodejs.org and run again.");
        }
        Path main = appiumMain();
        if (main == null) {
            log("Appium is not installed - installing appium@" + APPIUM_VERSION + " with npm (once)");
            run(npm("install", "-g", "appium@" + APPIUM_VERSION), 600);
            main = appiumMain();
            if (main == null) throw new IllegalStateException("Appium did not install. Run: npm install -g appium@" + APPIUM_VERSION);
        }
        String appiumHome = System.getenv("APPIUM_HOME");
        Path driver = Paths.get(appiumHome != null && !appiumHome.isBlank() ? appiumHome : Paths.get(System.getProperty("user.home"), ".appium").toString(),
                "node_modules", "appium-uiautomator2-driver");
        if (!Files.isDirectory(driver)) {
            log("installing Appium's UiAutomator2 driver " + UIAUTOMATOR2_VERSION + " (once)");
            run(List.of("node", main.toString(), "driver", "install", "uiautomator2@" + UIAUTOMATOR2_VERSION), 600);
            if (!Files.isDirectory(driver)) {
                throw new IllegalStateException("The UiAutomator2 driver did not install. Run: appium driver install uiautomator2@"
                        + UIAUTOMATOR2_VERSION);
            }
        }
        // Its own process, left running after the tests like run-tests.ps1's; the log stays out of target/ so mvn clean
        // never trips over the open file.
        Path appiumLog = Paths.get(System.getProperty("java.io.tmpdir"), "appium-" + port + ".log");
        try {
            new ProcessBuilder("node", main.toString(), "--base-path=/wd/hub", "--allow-insecure=adb_shell", "--port", String.valueOf(port))
                    .redirectErrorStream(true)
                    .redirectOutput(appiumLog.toFile())
                    .start();
        } catch (IOException e) {
            throw new IllegalStateException("Could not start Appium: " + e.getMessage(), e);
        }
        long deadline = System.currentTimeMillis() + 60_000;
        while (System.currentTimeMillis() < deadline) {
            if (listening(port)) {
                log("Appium started on port " + port + " (log: " + appiumLog + ")");
                return;
            }
            pause(1000);
        }
        throw new IllegalStateException("Appium did not start listening on port " + port + " within 60 s; see " + appiumLog);
    }

    // ── the app ──────────────────────────────────────────────────────────────────

    /** The APMS package on the device; with a size, only the one whose installed APK is that file (base.apk is kept as is). */
    private static String installedPackage(String udid, long apkSize) {
        for (String candidate : APMS_PACKAGES) {
            String path = Arrays.stream(adb(udid, 30, "shell", "pm", "path", candidate).split("\\R"))
                    .map(String::trim).filter(l -> l.startsWith("package:")).map(l -> l.substring("package:".length()))
                    .filter(l -> l.endsWith("base.apk")).findFirst().orElse(null);
            if (path == null) continue;
            if (apkSize < 0) return candidate;
            if (adb(udid, 30, "shell", "stat", "-c", "%s", path).trim().equals(String.valueOf(apkSize))) return candidate;
        }
        return null;
    }

    private static String ensureApp(String udid) {
        Path apk = apkFile();
        if (apk == null) {
            String installed = installedPackage(udid, -1);
            if (installed == null) {
                throw new IllegalStateException("No APK on this computer and no APMS app on " + udid + ". Put the APK at "
                        + Paths.get(System.getProperty("user.home"), "ApkFiles", "ApmsCustomer.apk") + " or pass -Dapp=<path>.");
            }
            log("no APK on this computer - testing the " + installed + " already on " + udid);
            return installed;
        }
        long size;
        try {
            size = Files.size(apk);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + apk + ": " + e.getMessage(), e);
        }
        String installed = installedPackage(udid, size);
        if (installed != null) return installed;

        // The QA build carries Flutter for ARM only but x86_64 copies of some plugin libraries. Left to choose, Android
        // installs it as x86_64 and the app dies at launch loading libflutter.so; forced to arm64 the emulator translates it.
        boolean armOnly;
        try (ZipFile zip = new ZipFile(apk.toFile())) {
            Set<String> abis = zip.stream().map(e -> e.getName()).filter(n -> n.startsWith("lib/") && n.endsWith("/libflutter.so"))
                    .map(n -> n.split("/")[1]).collect(Collectors.toSet());
            armOnly = abis.contains("arm64-v8a") && !abis.contains("x86_64");
        } catch (IOException e) {
            throw new IllegalStateException(apk + " is not a readable APK: " + e.getMessage(), e);
        }
        log("installing " + apk.getFileName() + (armOnly ? " as arm64-v8a" : "") + " on " + udid);
        List<String> install = new ArrayList<>(List.of("install", "-r", "-g"));
        if (armOnly) install.addAll(List.of("--abi", "arm64-v8a"));
        install.add(apk.toString());
        String out = adb(udid, 300, install.toArray(new String[0]));
        if (out.contains("INSTALL_FAILED_VERSION_DOWNGRADE") || out.contains("INSTALL_FAILED_UPDATE_INCOMPATIBLE")) {
            // a newer or differently signed build of the same app is in the way: on a test device, replace it
            String apkPackage = apkPackage(apk);
            if (apkPackage != null) {
                log("replacing the " + apkPackage + " on " + udid + " (" + (out.contains("DOWNGRADE") ? "newer build" : "other signature") + ")");
                adb(udid, 60, "uninstall", apkPackage);
                out = adb(udid, 300, install.toArray(new String[0]));
            }
        }
        installed = installedPackage(udid, size);
        if (installed == null) {
            throw new IllegalStateException(apk.getFileName() + " did not install on " + udid + ": " + out.trim()
                    + " (an older APMS app may block it: uninstall it from the device)");
        }
        return installed;
    }

    /** The APK's package, read with the SDK's aapt2; null when this SDK has no build-tools. */
    private static String apkPackage(Path apk) {
        Path root = sdkRoot();
        Path buildTools = root == null ? null : root.resolve("build-tools");
        if (buildTools != null && Files.isDirectory(buildTools)) {
            try (Stream<Path> versions = Files.list(buildTools)) {
                Path aapt2 = versions.map(v -> v.resolve(WINDOWS ? "aapt2.exe" : "aapt2")).filter(Files::isRegularFile)
                        .max(Comparator.comparing(p -> p.getParent().getFileName().toString())).orElse(null);
                if (aapt2 != null) {
                    Matcher m = Pattern.compile("package: name='([^']+)'").matcher(run(List.of(aapt2.toString(), "dump", "badging", apk.toString()), 60));
                    if (m.find()) return m.group(1);
                }
            } catch (IOException ignored) {
                // no build-tools to read it with
            }
        }
        return null;
    }

    // ── device hygiene ───────────────────────────────────────────────────────────

    /** A cold-booted emulator raises "System UI isn't responding" a minute or two after boot; left up it covers the app. */
    private static void closeNotRespondingDialog(String udid) {
        for (int attempt = 0; attempt < 3; attempt++) {
            if (!adb(udid, 20, "shell", "dumpsys window | grep mCurrentFocus").contains("Not Responding")) return;
            adb(udid, 30, "shell", "uiautomator", "dump", "/sdcard/anr.xml");
            String xml = adb(udid, 20, "shell", "cat", "/sdcard/anr.xml");
            Matcher m = Pattern.compile("text=\"Close app\"[^>]*bounds=\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\"").matcher(xml);
            if (!m.find()) return;
            int x = (Integer.parseInt(m.group(1)) + Integer.parseInt(m.group(3))) / 2;
            int y = (Integer.parseInt(m.group(2)) + Integer.parseInt(m.group(4))) / 2;
            adb(udid, 20, "shell", "input", "tap", String.valueOf(x), String.valueOf(y));
            log("closed a 'not responding' dialog");
            utilities.ElementUtils.waitFor("the 'not responding' dialog to go", java.time.Duration.ofSeconds(15), java.time.Duration.ofMillis(500),
                    () -> adb(udid, 20, "shell", "dumpsys window | grep mCurrentFocus").contains("Not Responding") ? null : Boolean.TRUE);
        }
    }

    /** An emulator's Wi-Fi can hand out a dead IPv6 resolver while LTE works; the app then cannot reach the backend. */
    private static void ensureNetwork(String udid) {
        if (!udid.startsWith("emulator-")) return;
        for (String agent : adb(udid, 30, "shell", "dumpsys", "connectivity").split("NetworkAgentInfo")) {
            if (agent.contains("type: WIFI") && agent.contains("lastValidated{false}")) {
                log("emulator Wi-Fi is not validated (dead DNS) - switching to LTE");
                adb(udid, 20, "shell", "svc", "wifi", "disable");
                return;
            }
        }
    }

    /** The keypad checks read the keys Gboard publishes; Appium's own keyboard publishes none. */
    private static void ensureKeyboard(String udid) {
        if (adb(udid, 20, "shell", "settings", "get", "secure", "default_input_method").trim().equals(GBOARD)) return;
        if (!adb(udid, 20, "shell", "ime", "list", "-s").contains(GBOARD)) {
            log("WARNING: this device has no Gboard, so the keypad checks will fail. Use an emulator with a Google APIs or"
                    + " Google Play image.");
            return;
        }
        adb(udid, 20, "shell", "ime", "enable", GBOARD);
        adb(udid, 20, "shell", "ime", "set", GBOARD);
        log("keyboard switched to Gboard");
    }

    /** The upload scenarios pick files by name in the Android file picker; a new device has none. */
    private static void syncUploadFiles(String udid) {
        Path folder = Paths.get(System.getProperty("user.dir"), "device-files");
        Set<String> inDownload = listing(udid, "/sdcard/Download/");
        Set<String> inPictures = listing(udid, "/sdcard/Pictures/");
        List<String> pushed = new ArrayList<>();
        if (Files.isDirectory(folder)) {
            try (Stream<Path> files = Files.list(folder)) {
                for (Path file : files.filter(Files::isRegularFile).collect(Collectors.toList())) {
                    String name = file.getFileName().toString();
                    if (!inDownload.contains(name)) pushed.add(push(udid, file, "/sdcard/Download/" + name));
                    if (PICTURE_FILES.contains(name) && !inPictures.contains(name)) pushed.add(push(udid, file, "/sdcard/Pictures/" + name));
                }
            } catch (IOException e) {
                log("WARNING: could not read " + folder + ": " + e.getMessage());
            }
        } else {
            log("WARNING: no device-files folder under " + folder.getParent() + " - the upload scenarios need its files");
        }
        for (Map.Entry<String, Long> pdf : PADDED_PDFS.entrySet()) {
            if (inDownload.contains(pdf.getKey())) continue;
            try {
                Path temp = Files.createTempDirectory("apms-pdf").resolve(pdf.getKey());
                writePaddedPdf(temp, pdf.getValue());
                pushed.add(push(udid, temp, "/sdcard/Download/" + pdf.getKey()));
                Files.delete(temp);
                Files.delete(temp.getParent());
            } catch (IOException e) {
                log("WARNING: could not make " + pdf.getKey() + ": " + e.getMessage());
            }
        }
        if (pushed.isEmpty()) return;
        // the picker lists what the media store knows, so index the new files
        for (String path : pushed) {
            adb(udid, 20, "shell", "am", "broadcast", "-a", "android.intent.action.MEDIA_SCANNER_SCAN_FILE", "-d", "file://" + path);
        }
        adb(udid, 60, "shell", "content", "call", "--uri", "content://media", "--method", "scan_volume", "--arg", "external_primary");
        log("copied " + pushed.size() + " upload test file(s) to " + udid);
    }

    private static Set<String> listing(String udid, String folder) {
        return Arrays.stream(adb(udid, 20, "shell", "ls", folder).split("\\R")).map(String::trim)
                .filter(s -> !s.isEmpty()).collect(Collectors.toSet());
    }

    private static String push(String udid, Path file, String devicePath) {
        adb(udid, 120, "push", file.toString(), devicePath);
        return devicePath;
    }

    /** A one-page PDF padded to the exact size with a comment line. */
    private static void writePaddedPdf(Path path, long size) throws IOException {
        byte[] head = ("%PDF-1.4\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
                + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 200 200]>>endobj\n%").getBytes(StandardCharsets.US_ASCII);
        byte[] tail = "\ntrailer<</Root 1 0 R>>\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        byte[] chunk = new byte[1 << 20];
        Arrays.fill(chunk, (byte) 'A');
        try (OutputStream out = Files.newOutputStream(path)) {
            out.write(head);
            long left = size - head.length - tail.length;
            while (left > 0) {
                int n = (int) Math.min(left, chunk.length);
                out.write(chunk, 0, n);
                left -= n;
            }
            out.write(tail);
        }
    }

    // ── helpers ──────────────────────────────────────────────────────────────────

    /** Runs a command and returns its output (stdout and stderr), or "" when it cannot run or overruns its time. */
    private static String run(List<String> command, int timeoutSecs) {
        Path out = null;
        try {
            out = Files.createTempFile("apms-setup", ".out");
            Process process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(out.toFile()).start();
            if (!process.waitFor(timeoutSecs, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                log("WARNING: " + String.join(" ", command) + " did not finish in " + timeoutSecs + " s");
            }
            return Files.readString(out, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        } finally {
            if (out != null) {
                try {
                    Files.deleteIfExists(out);
                } catch (IOException ignored) {
                    // a temp file the OS cleans up
                }
            }
        }
    }

    /** Bootstrap-only wait (emulator boot, Appium start) - never used by a test step. */
    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(String message) {
        System.out.println("[LocalSetup] " + message);
    }
}
