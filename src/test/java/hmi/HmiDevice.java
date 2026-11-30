package hmi;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import hmi.agent.HmiScreenAgent;
import testBase.LocalSetup;
import utilities.ElementUtils;

public final class HmiDevice {

    public static final String PACKAGE = "apms-hmi-operator-console";
    private static final String LAUNCHER = "/opt/apms-hmi-operator-console/bin/ApmsHmiOperatorConsole";
    private static final String APP_PROCESS = "ApmsHmiOperator";
    private static final String WINDOW_TITLE = "Modbus Operator Console";
    private static final String DESKTOP_USER = "linaro";
    private static final String USER_HOME = "/home/linaro";
    private static final String APP_DATA = USER_HOME + "/.apms";
    private static final String WORK_DIR = "/root/apms-hmi-automation";
    private static final String AGENT_DIR = "/tmp/apms-hmi-automation";
    private static final String AGENT_JAR = AGENT_DIR + "/hmi-screen-agent.jar";
    private static final String ATTACH_PY = AGENT_DIR + "/attach.py";
    private static final String UNIT = "apms-hmi-under-test";
    private static final String CONSOLE_ENV = "/etc/apms/console.env";
    private static final String KIOSK_LAUNCHER = "/usr/local/bin/apms-kiosk-launch.sh";
    private static final String X_ENV = "DISPLAY=:0 XAUTHORITY=" + USER_HOME + "/.Xauthority";
    private static final Duration POLL = Duration.ofMillis(250);
    /**
     * The exit marker at the end of a line - right after output without a newline too ("2.0.8.2__EXIT=0"); the last one
     * counts, as stray stderr can arrive after it.
     */
    private static final Pattern EXIT = Pattern.compile("(?m)__EXIT=(\\d+)[ \\t\\r]*$");
    private static final Pattern IP = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}");

    private static HmiDevice instance;

    private final String adb;
    private final String serial;
    private int localPort;
    private Path localAgentJar;
    private Path localAttachPy;

    private HmiDevice(String adb, String serial) {
        this.adb = adb;
        this.serial = serial;
    }

    public static synchronized HmiDevice get() {
        if (instance == null) {
            String adb = LocalSetup.adbCommand();
            instance = new HmiDevice(adb, findSerial(adb));
            System.out.println("[HMI] device " + instance.serial + " over USB, HMI app " + instance.installedVersion());
        }
        return instance;
    }

    public static synchronized HmiDevice ifUsed() {
        return instance;
    }

    public String serial() {
        return serial;
    }

    private static String findSerial(String adb) {
        String wanted = firstNonBlank(System.getProperty("hmi.udid"), System.getenv("APMS_HMI_UDID"));
        String devices = run(List.of(adb, "devices"), 20).output();
        List<String> candidates = new ArrayList<>();
        for (String line : devices.split("\\R")) {
            String[] cols = line.trim().split("\\s+");
            if (cols.length == 2 && cols[1].equals("device") && !cols[0].startsWith("emulator-")) {
                candidates.add(cols[0]);
            }
        }
        if (wanted != null) {
            if (!candidates.contains(wanted)) {
                throw new IllegalStateException("HMI " + wanted + " (hmi.udid) is not attached: adb devices lists " + devices.trim());
            }
            return wanted;
        }
        for (String candidate : candidates) {
            Result probe = run(List.of(adb, "-s", candidate, "shell", "test -x " + LAUNCHER + " && echo HMI_FOUND"), 20);
            if (probe.output().contains("HMI_FOUND")) {
                return candidate;
            }
        }
        throw new IllegalStateException("No HMI over USB: adb devices lists [" + devices.trim().replace('\n', ' ')
                + "] and none of the non-emulator devices has " + LAUNCHER
                + ". Connect the HMI's USB cable (adb must list it as 'device') or set -Dhmi.udid.");
    }

    // ═══════════════════════════════════════════════════════
    //  SHELL
    // ═══════════════════════════════════════════════════════

    public String shell(String script, int timeoutSecs) {
        String what = script.contains("xdotool") ? script.substring(script.indexOf("xdotool")) : script;
        return utilities.ActionTimeline.time("hmi-command", what.length() > 80 ? what.substring(0, 80) : what, () -> shellNow(script, timeoutSecs));
    }

    private String shellNow(String script, int timeoutSecs) {
        Result result = run(List.of(adb, "-s", serial, "shell", script + "; echo __EXIT=$?"), timeoutSecs);
        Matcher exit = EXIT.matcher(result.output());
        int start = -1;
        String status = null;
        while (exit.find()) {
            start = exit.start();
            status = exit.group(1);
        }
        if (status == null) {
            throw new IllegalStateException("HMI shell gave no exit status for [" + script + "]: " + result.output());
        }
        String output = result.output().substring(0, start).trim();
        if (!status.equals("0")) {
            throw new IllegalStateException("HMI shell failed (exit " + status + ") for [" + script + "]: " + output);
        }
        return output;
    }

    private String asDesktopUser(String command) {
        return "su " + DESKTOP_USER + " -c " + quote(X_ENV + " " + command);
    }

    private static String quote(String text) {
        return "'" + text.replace("'", "'\\''") + "'";
    }

    // ═══════════════════════════════════════════════════════
    //  INPUT
    // ═══════════════════════════════════════════════════════

    public void tap(int x, int y) {
        shell(asDesktopUser("xdotool mousemove " + x + " " + y + " click 1"), 15);
    }

    public void tap(HmiNode node) {
        if (!node.onScreen()) {
            throw new IllegalStateException("HMI control is not on screen, cannot tap it: " + node);
        }
        tap(node.centerX(), Math.min(node.centerY(), screenBottom() - 2));
    }

    public void tapAll(List<HmiNode> nodes) {
        StringBuilder chain = new StringBuilder("xdotool");
        for (HmiNode node : nodes) {
            if (!node.onScreen()) {
                throw new IllegalStateException("HMI control is not on screen, cannot tap it: " + node);
            }
            chain.append(" mousemove ").append(node.centerX()).append(' ').append(node.centerY()).append(" click 1");
        }
        shell(asDesktopUser(chain.toString()), 20);
    }

    /** Presses keys on the focused field, e.g. "ctrl+a BackSpace" (xdotool key names). */
    public void keys(String keysyms) {
        shell(asDesktopUser("xdotool key --delay 60 " + keysyms), 20);
    }

    /** Types into the focused field as a keyboard would (the HMI's text fields take key events). */
    public void typeText(String text) {
        shell(asDesktopUser("xdotool type --delay 60 " + quote(text)), 20);
    }

    public void tapRepeatedly(HmiNode node, int times) {
        shell(asDesktopUser("xdotool mousemove " + node.centerX() + " " + node.centerY() + " click --repeat " + times + " --delay 60 1"), 15);
    }

    public void scroll(int x, int y, int notches) {
        int button = notches > 0 ? 5 : 4;
        shell(asDesktopUser("xdotool mousemove " + x + " " + y + " click --repeat " + Math.abs(notches) + " --delay 40 " + button), 15);
    }

    private int screenBottom() {
        return 800;
    }

    // ═══════════════════════════════════════════════════════
    //  SCREEN
    // ═══════════════════════════════════════════════════════

    public List<HmiNode> tree() {
        return utilities.ActionTimeline.time("hmi-read", "HMI screen tree", this::treeNow);
    }

    private List<HmiNode> treeNow() {
        ensureAgent();
        String answer = request("TREE");
        if (!answer.endsWith("END\n")) {
            throw new IllegalStateException("HMI screen agent answered without END: " + answer.lines().limit(3).toList());
        }
        List<HmiNode> nodes = new ArrayList<>();
        int index = 0;
        for (String line : answer.split("\n")) {
            if (line.isEmpty() || line.equals("END")) {
                continue;
            }
            HmiNode node = HmiNode.parse(index++, line);
            if (node.isCompose()) {
                nodes.add(node);
            }
        }
        return nodes;
    }

    public byte[] screenshot() {
        try {
            shell("mkdir -p " + AGENT_DIR + " && chmod 777 " + AGENT_DIR + " && " + asDesktopUser("scrot -o " + AGENT_DIR + "/screen.png"), 20);
            return runBytes(List.of(adb, "-s", serial, "exec-out", "cat " + AGENT_DIR + "/screen.png"), 20);
        } catch (RuntimeException e) {
            System.out.println("[HMI] screenshot skipped: " + e.getMessage());
            return null;
        }
    }

    // ═══════════════════════════════════════════════════════
    //  APP LIFECYCLE
    // ═══════════════════════════════════════════════════════

    /** How many copies of the HMI app run (each is a top-level process with one child): more than 1 is never right. */
    public int appCopies() {
        String out = shell("for p in $(pgrep -u " + DESKTOP_USER + " -x " + APP_PROCESS + "); do ps -o ppid= -p $p; done | grep -c '^ *1$' || true", 15).trim();
        return out.isEmpty() ? 0 : Integer.parseInt(out);
    }

    public int appPid() {
        String out = shell("pgrep -u " + DESKTOP_USER + " -x " + APP_PROCESS + " | head -1 || true", 15);
        return out.isBlank() ? 0 : Integer.parseInt(out.trim());
    }

    /**
     * The HMI's own service that keeps its app running for the operators (Restart=always, RestartSec=5). While it is up,
     * every app the tests stop comes back within 5 s beside the one they start: two copies, the screen shows one while
     * the screen agent reads the other, and taps seem lost (runs 25-27, 2026-11-17: a mobile number typed as 10 taps
     * showed 2 digits, the tree kept reading "5 / 10" for minutes). It is stopped while the tests drive the app and
     * started again when the run ends. (Every copy draws in software on this HMI - "glx: failed to create dri3 screen",
     * "Cannot create Linux GL context" - and that is harmless: the copy at 13:15 that day did, and worked.)
     */
    private static final String KIOSK_SERVICE = "apms-kiosk.service";
    private boolean kioskStopped;

    private void stopKioskService() {
        if (kioskStopped) {
            return;
        }
        // enabled = the HMI is meant to run it: whatever its state now, it runs again when the run ends
        if (shell("systemctl is-enabled " + KIOSK_SERVICE + " 2>/dev/null || true", 10).trim().equals("enabled")) {
            Runtime.getRuntime().addShutdownHook(new Thread(this::restoreKioskService, "hmi-kiosk-restore"));
        }
        kioskStopped = true;
        // a restore an earlier run scheduled must not start the kiosk's app in the middle of this one
        shell("systemctl stop 'apms-kiosk-restore-*.timer' 2>/dev/null; true", 15);
        String state = shell("systemctl is-active " + KIOSK_SERVICE + " 2>/dev/null || true", 10).trim();
        if (!state.equals("active") && !state.equals("activating")) {
            return;
        }
        shell("systemctl stop --no-block " + KIOSK_SERVICE + " 2>/dev/null; true", 15);
        if (ElementUtils.waitFor("the HMI's " + KIOSK_SERVICE + " stopped", Duration.ofSeconds(20), POLL,
                // "failed" is stopped too: its app exits non-zero on SIGTERM (2026-11-17)
                () -> List.of("inactive", "failed").contains(shell("systemctl is-active " + KIOSK_SERVICE + " 2>/dev/null || true", 10).trim()) ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("The HMI's " + KIOSK_SERVICE + " did not stop within 20 s: it would keep a second app running beside the tested one");
        }
        System.out.println("[HMI] stopped the HMI's own " + KIOSK_SERVICE + " for the run (it restarts its app within 5 s); it is started again at the end");
    }

    /** At the end of the run: the tested app stops and the HMI's own service runs the app again, as the operators use it. */
    private void restoreKioskService() {
        try {
            stopApp();
            run(List.of(adb, "-s", serial, "shell", "systemctl reset-failed " + KIOSK_SERVICE + " 2>/dev/null; systemctl start --no-block " + KIOSK_SERVICE), 30);
            System.out.println("[HMI] started the HMI's own " + KIOSK_SERVICE + " again");
        } catch (RuntimeException e) {
            System.out.println("[HMI] could not start the HMI's " + KIOSK_SERVICE + " again (start it with: systemctl start " + KIOSK_SERVICE + "): " + e.getMessage());
        }
    }

    public void stopApp() {
        stopKioskService();
        // --no-block: an app drawing in software can take longer than the shell's 20 s to stop, and a blocking
        // systemctl stop then left the shell without an exit status (2026-11-17); the wait below covers the stop.
        // pkill: any number of app processes and no quotes - Windows drops the quotes around "$P" on its way to the HMI, and
        // with two processes "[ -z 2284437 2284438 ]" printed an error after the exit marker (runs 61 and 64, 2026-11-18)
        shell("systemctl stop --no-block " + UNIT + " 2>/dev/null; systemctl reset-failed " + UNIT + " 2>/dev/null; "
                + "pkill -TERM -u " + DESKTOP_USER + " -x " + APP_PROCESS + "; true", 20);
        if (ElementUtils.waitFor("HMI app stopped", Duration.ofSeconds(20), POLL, () -> appPid() == 0) == null) {
            shell("pkill -KILL -u " + DESKTOP_USER + " -x " + APP_PROCESS + "; true", 15);
            if (ElementUtils.waitFor("HMI app killed", Duration.ofSeconds(10), POLL, () -> appPid() == 0) == null) {
                throw new IllegalStateException("The HMI app (process " + appPid() + ") did not stop after SIGTERM and SIGKILL");
            }
        }
        System.out.println("[HMI] app stopped");
    }

    /** Starts the tested app: the only copy on the HMI (see {@link #KIOSK_SERVICE}). */
    public void startApp() {
        stopKioskService();
        launchApp();
        int copies = appCopies();
        if (copies != 1) {
            throw new IllegalStateException("The HMI runs " + copies + " copies of its app after the start; the tests need exactly one"
                    + " (the screen would show one copy while the tests read another)");
        }
        System.out.println("[HMI] app started (process " + appPid() + ")");
    }

    private void launchApp() {
        String uid = shell("id -u " + DESKTOP_USER, 10).trim();
        shell("systemctl reset-failed " + UNIT + " 2>/dev/null; systemd-run --quiet --unit=" + UNIT
                + " --uid=" + DESKTOP_USER + " --gid=" + DESKTOP_USER + " --working-directory=" + USER_HOME
                + " -E DISPLAY=:0 -E XAUTHORITY=" + USER_HOME + "/.Xauthority -E HOME=" + USER_HOME + " -E USER=" + DESKTOP_USER
                + " -E XDG_RUNTIME_DIR=/run/user/" + uid + " -E DBUS_SESSION_BUS_ADDRESS=unix:path=/run/user/" + uid + "/bus"
                + " -p EnvironmentFile=-" + CONSOLE_ENV + " -p StandardOutput=journal -p StandardError=journal "
                + "$(test -x " + KIOSK_LAUNCHER + " && echo " + KIOSK_LAUNCHER + ") " + LAUNCHER, 30);
        Object window = ElementUtils.waitFor("HMI app window", Duration.ofSeconds(90), Duration.ofMillis(500),
                () -> shell(asDesktopUser("xdotool search --onlyvisible --name " + quote(WINDOW_TITLE) + " | head -1 || true"), 15).isBlank() ? null : Boolean.TRUE);
        if (window == null) {
            throw new IllegalStateException("The HMI app window '" + WINDOW_TITLE + "' did not open within 90 s of starting " + LAUNCHER);
        }
        if (ElementUtils.waitFor("HMI app screen drawn", Duration.ofSeconds(30), POLL, () -> tree().size() > 3 ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("The HMI app window opened but its screen showed no controls within 30 s");
        }
    }

    public void resetToFirstLaunch() {
        stopApp();
        clearAppData();
        startApp();
    }

    public void installFromDeb(Path deb) {
        String remote = WORK_DIR + "/" + deb.getFileName();
        shell("mkdir -p " + WORK_DIR, 10);
        String remoteMd5 = shell("md5sum " + remote + " 2>/dev/null | cut -c1-32 || true", 30).trim();
        if (!remoteMd5.equals(md5(deb))) {
            Result push = run(List.of(adb, "-s", serial, "push", deb.toString(), remote), 300);
            if (push.exit() != 0) {
                throw new IllegalStateException("Could not copy " + deb + " to the HMI: " + push.output());
            }
        }
        stopApp();
        shell("dpkg -r " + PACKAGE + " >/dev/null", 120);
        clearAppData();
        shell("dpkg -i " + remote + " >/dev/null", 300);
        System.out.println("[HMI] installed " + deb.getFileName() + " (" + installedVersion() + ")");
        startApp();
    }

    private void clearAppData() {
        String left = shell("rm -rf " + APP_DATA + "; redis-cli --scan --pattern 'apms:*' | while read -r k; do redis-cli del \"$k\" >/dev/null; done; "
                + "redis-cli --scan --pattern 'apms:*' | wc -l", 120).trim();
        if (!left.equals("0")) {
            throw new IllegalStateException("The HMI app data was not cleared: " + left + " Redis keys apms:* are left");
        }
        System.out.println("[HMI] app data cleared (" + APP_DATA + ", Redis apms:*)");
    }

    public String installedVersion() {
        return shell("dpkg-query -W -f='${Version}' " + PACKAGE + " 2>/dev/null || true", 15).trim();
    }

    public boolean portAnswers(String ip, int port) {
        if (!IP.matcher(ip).matches() || port < 1 || port > 65535) {
            throw new IllegalArgumentException("Not an IPv4 address and port: " + ip + ":" + port);
        }
        return shell("timeout 3 bash -c '</dev/tcp/" + ip + "/" + port + "' 2>/dev/null && echo OPEN || echo CLOSED", 15).contains("OPEN");
    }

    public static Path debFile() {
        String given = firstNonBlank(System.getProperty("hmi.deb"), System.getenv("APMS_HMI_DEB"));
        if (given != null) {
            Path path = Paths.get(given);
            return Files.isRegularFile(path) ? path : null;
        }
        Path folder = Paths.get(System.getProperty("user.home"), "ApkFiles");
        if (!Files.isDirectory(folder)) {
            return null;
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(p -> p.getFileName().toString().startsWith(PACKAGE + "_") && p.toString().endsWith(".deb"))
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified())).orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * The tested app killed outright (SIGKILL, no shutdown of its own - as a crash or a power cut leaves it) and started
     * again.
     */
    public void killAndStartApp() {
        killApp();
        startApp();
    }

    /** The tested app killed outright (SIGKILL), left down until startApp(). */
    public void killApp() {
        stopKioskService();
        shell("pkill -KILL -u " + DESKTOP_USER + " -x " + APP_PROCESS + "; true", 15);
        if (ElementUtils.waitFor("HMI app killed", Duration.ofSeconds(15), POLL, () -> appPid() == 0) == null) {
            throw new IllegalStateException("The HMI app (process " + appPid() + ") did not die on SIGKILL");
        }
    }

    public void restartApp() {
        stopApp();
        startApp();
    }

    // ═══════════════════════════════════════════════════════
    //  SCREEN AGENT
    // ═══════════════════════════════════════════════════════

    private void ensureAgent() {
        if (ping()) {
            return;
        }
        int pid = appPid();
        if (pid == 0) {
            throw new IllegalStateException("The HMI app is not running, so its screen cannot be read");
        }
        pushAgentFiles();
        String answer = shell("su " + DESKTOP_USER + " -c " + quote("python3 " + ATTACH_PY + " " + pid + " " + AGENT_JAR + " " + HmiScreenAgent.DEFAULT_PORT), 60);
        if (!answer.contains("return code: 0")) {
            throw new IllegalStateException("The HMI screen agent did not load into the HMI app (process " + pid + "): " + answer);
        }
        if (ElementUtils.waitFor("HMI screen agent answers", Duration.ofSeconds(10), POLL, () -> ping() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("The HMI screen agent loaded into process " + pid + " but does not answer on port " + HmiScreenAgent.DEFAULT_PORT);
        }
    }

    private boolean ping() {
        try {
            return request("PING").startsWith("PONG");
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private String request(String command) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            if (localPort == 0) {
                forward();
            }
            try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), localPort)) {
                socket.setSoTimeout(20_000);
                Writer out = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
                out.write(command + "\n");
                out.flush();
                StringBuilder answer = new StringBuilder();
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                for (String line = in.readLine(); line != null; line = in.readLine()) {
                    answer.append(line).append('\n');
                }
                if (answer.length() == 0) {
                    throw new IllegalStateException("HMI screen agent closed the connection without an answer");
                }
                if (answer.toString().startsWith("ERROR")) {
                    throw new IllegalStateException("HMI screen agent: " + answer.toString().trim());
                }
                return answer.toString();
            } catch (IOException e) {
                localPort = 0;
                if (attempt == 2) {
                    throw new IllegalStateException("HMI screen agent unreachable: " + e.getMessage());
                }
            }
        }
        throw new IllegalStateException("HMI screen agent unreachable");
    }

    private void forward() {
        Result result = run(List.of(adb, "-s", serial, "forward", "tcp:0", "tcp:" + HmiScreenAgent.DEFAULT_PORT), 20);
        String port = result.output().trim();
        if (result.exit() != 0 || !port.matches("\\d+")) {
            throw new IllegalStateException("adb forward to the HMI failed: " + result.output());
        }
        localPort = Integer.parseInt(port);
    }

    private void pushAgentFiles() {
        try {
            if (localAgentJar == null) {
                Path dir = Files.createDirectories(Paths.get("target", "hmi"));
                localAgentJar = buildAgentJar(dir.resolve("hmi-screen-agent.jar"));
                localAttachPy = dir.resolve("attach.py");
                try (InputStream in = HmiDevice.class.getResourceAsStream("/hmi/attach.py")) {
                    if (in == null) {
                        throw new IllegalStateException("hmi/attach.py is missing from the test resources");
                    }
                    Files.write(localAttachPy, in.readAllBytes());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not build the HMI screen agent: " + e.getMessage(), e);
        }
        shell("mkdir -p " + AGENT_DIR + " && chmod 777 " + AGENT_DIR, 10);
        for (Path local : List.of(localAgentJar, localAttachPy)) {
            Result push = run(List.of(adb, "-s", serial, "push", local.toAbsolutePath().toString(), AGENT_DIR + "/" + local.getFileName()), 60);
            if (push.exit() != 0) {
                throw new IllegalStateException("Could not copy " + local.getFileName() + " to the HMI: " + push.output());
            }
        }
        shell("chown -R " + DESKTOP_USER + ":" + DESKTOP_USER + " " + AGENT_DIR, 10);
    }

    private static Path buildAgentJar(Path jar) throws IOException {
        Manifest manifest = new Manifest();
        Attributes main = manifest.getMainAttributes();
        main.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        main.putValue("Agent-Class", HmiScreenAgent.class.getName());
        main.putValue("Premain-Class", HmiScreenAgent.class.getName());
        String entry = HmiScreenAgent.class.getName().replace('.', '/') + ".class";
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar), manifest);
             InputStream in = HmiScreenAgent.class.getResourceAsStream("/" + entry)) {
            if (in == null) {
                throw new IOException(entry + " is not on the test classpath");
            }
            out.putNextEntry(new JarEntry(entry));
            in.transferTo(out);
            out.closeEntry();
        }
        return jar;
    }

    // ═══════════════════════════════════════════════════════
    //  PROCESSES
    // ═══════════════════════════════════════════════════════

    private record Result(int exit, String output) {
    }

    private static Result run(List<String> command, int timeoutSecs) {
        Path output = null;
        try {
            output = Files.createTempFile("apms-hmi-", ".txt");
            Process process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(output.toFile()).start();
            if (!process.waitFor(timeoutSecs, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("Timed out after " + timeoutSecs + " s: " + String.join(" ", command));
            }
            return new Result(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Could not run " + String.join(" ", command) + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted: " + String.join(" ", command), e);
        } finally {
            if (output != null) {
                output.toFile().delete();
            }
        }
    }

    private static byte[] runBytes(List<String> command, int timeoutSecs) {
        Path output = null;
        try {
            output = Files.createTempFile("apms-hmi-", ".bin");
            Process process = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).redirectOutput(output.toFile()).start();
            if (!process.waitFor(timeoutSecs, TimeUnit.SECONDS) || process.exitValue() != 0) {
                process.destroyForcibly();
                throw new IllegalStateException("Failed: " + String.join(" ", command));
            }
            return Files.readAllBytes(output);
        } catch (IOException e) {
            throw new IllegalStateException("Could not run " + String.join(" ", command) + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted: " + String.join(" ", command), e);
        } finally {
            if (output != null) {
                output.toFile().delete();
            }
        }
    }

    private static String md5(Path file) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("MD5").digest(Files.readAllBytes(file)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not read " + file + ": " + e.getMessage(), e);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}
