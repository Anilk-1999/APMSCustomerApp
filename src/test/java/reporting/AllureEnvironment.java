package reporting;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.qameta.allure.util.PropertiesUtils;
import utilities.RunSettings;

/**
 * The files Allure reads from its results folder besides the results themselves, written at the start of every run
 * (run-tests.ps1 empties the folder before each run):
 * <ul>
 *   <li>categories.json: the Categories tab, failures sorted by cause (src/test/resources/allure/categories.json);</li>
 *   <li>environment.properties: the Environment panel, i.e. what a failure has to be read against: device, Android
 *       and app version, app environment and capabilities, the code's branch and commit, and what was selected;</li>
 *   <li>executor.json: the Executors panel and the report's title (which module, which kind of run, when).</li>
 * </ul>
 * Nothing here may stop a run: a fact that cannot be read is left out, and the reason is printed.
 */
final class AllureEnvironment {

    private static final String APP_PACKAGE = testBase.BaseClass.APP_PACKAGE;
    private static final String FEATURE_ROOT = "src/test/resources/features/CustomerLogin/";

    private AllureEnvironment() {
    }

    static void write() {
        Path dir = Paths.get(PropertiesUtils.loadAllureProperties().getProperty("allure.results.directory", "allure-results"));
        try {
            Files.createDirectories(dir);
            writeCategories(dir);
            writeEnvironment(dir);
        } catch (IOException e) {
            System.out.println("[Allure] could not write to " + dir + ": " + e.getMessage());
        }
    }

    private static void writeCategories(Path dir) throws IOException {
        try (InputStream in = AllureEnvironment.class.getResourceAsStream("/allure/categories.json")) {
            if (in == null) {
                System.out.println("[Allure] allure/categories.json is missing from the test resources: the Categories tab will use Allure's defaults");
                return;
            }
            Files.copy(in, dir.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void writeEnvironment(Path dir) throws IOException {
        Properties env = new Properties();
        String udid = System.getProperty("udid", "emulator-5554");
        env.setProperty("Device", udid);
        String device = run(testBase.LocalSetup.adbCommand(), "-s", udid, "shell",
                "getprop ro.product.model; getprop ro.build.version.release; dumpsys package " + APP_PACKAGE + " | grep -m 2 -E 'versionName|versionCode'");
        if (device != null) {
            String[] lines = device.split("\\R");
            if (lines.length >= 2) {
                env.setProperty("Device", udid + " (" + lines[0].trim() + ")");
                env.setProperty("Android", lines[1].trim());
            }
            String versionName = find(device, "versionName=(\\S+)");
            String versionCode = find(device, "versionCode=(\\d+)");
            env.setProperty("App", APP_PACKAGE + (versionName == null ? " (not installed?)" : " " + versionName
                    + (versionCode == null ? "" : " (build " + versionCode + ")")));
        }
        String branch = run("git", "rev-parse", "--abbrev-ref", "HEAD");
        String commit = run("git", "rev-parse", "--short", "HEAD");
        String changes = run("git", "status", "--porcelain", "--untracked-files=no");
        if (branch != null) {
            env.setProperty("Branch", branch.trim());
        }
        if (commit != null) {
            env.setProperty("Commit", commit.trim() + (changes != null && !changes.isBlank() ? " + uncommitted changes" : ""));
        }
        env.setProperty("Selection", selection());
        env.setProperty("Tags", System.getProperty("cucumber.filter.tags", "the runner's own tags"));
        env.setProperty("AppEnvironment", RunSettings.appEnvironment());
        try {
            Map<String, Object> extra = RunSettings.extraCapabilities();
            env.setProperty("Capabilities", extra.isEmpty() ? "BaseClass defaults" : "defaults + " + extra);
        } catch (IllegalArgumentException e) {
            env.setProperty("Capabilities", "invalid: " + e.getMessage());
        }
        env.setProperty("Appium", "http://127.0.0.1:" + System.getProperty("appiumPort", "4723").trim() + "/wd/hub");
        String started = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        env.setProperty("Started", started);
        String host = "this PC";
        try {
            host = InetAddress.getLocalHost().getHostName();
            env.setProperty("Host", host);
        } catch (IOException e) {
            System.out.println("[Allure] host name unknown: " + e.getMessage());
        }
        try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
            env.store(out, null);
        }
        writeExecutor(dir, host, started);
    }

    /** The Executors panel and the report's title: who ran what, so a report opened later still says what it is. */
    private static void writeExecutor(Path dir, String host, String started) throws IOException {
        String tags = System.getProperty("cucumber.filter.tags", "");
        String what = selection();
        String kind = !tags.isBlank() ? (tags.contains("@sanity") ? "Sanity" : "Tags " + tags)
                : what.matches("(?s).*\\.feature:\\d+.*") ? "Chosen scenarios" : "Full suite";
        String json = "{\"name\": " + quoted(host) + ", \"type\": \"local\""
                + ", \"buildName\": " + quoted(what + " · " + kind + " · " + RunSettings.appEnvironment() + " · " + started)
                + ", \"reportName\": " + quoted("APMS · " + featureNames(what)) + "}";
        Files.writeString(dir.resolve("executor.json"), json, StandardCharsets.UTF_8);
    }

    // The title shares a row with the report's pie chart, so it names features without folders or scenario lines; three
    // selected scenarios used to make it three paths long, running under the chart. The Executors panel keeps it all.
    private static String featureNames(String selection) {
        java.util.Set<String> names = new java.util.LinkedHashSet<>();
        for (String part : selection.split(", ")) {
            String name = part.replaceFirst("(:\\d+)+$", "").replaceFirst("\\.feature$", "");
            name = name.substring(name.lastIndexOf('/') + 1);
            if (!name.isBlank()) names.add(name);
        }
        java.util.List<String> list = new java.util.ArrayList<>(names);
        if (list.isEmpty()) return selection;
        return list.size() <= 2 ? String.join(", ", list) : list.get(0) + " + " + (list.size() - 1) + " more";
    }

    private static String quoted(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** The features run-tests.ps1 selected, without the login feature every run carries and the common folders. */
    private static String selection() {
        String features = System.getProperty("cucumber.features");
        if (features == null || features.isBlank()) {
            return "the runner's own features";
        }
        StringBuilder chosen = new StringBuilder();
        for (String part : features.split(",")) {
            String path = part.trim().replace('\\', '/');
            if (path.endsWith("01_Login.feature")) {
                continue;
            }
            int root = path.indexOf(FEATURE_ROOT);
            String shown = root >= 0 ? path.substring(root + FEATURE_ROOT.length()) : path;
            chosen.append(chosen.length() == 0 ? "" : ", ").append(shown.replaceFirst("^Configurations/", ""));
        }
        return chosen.length() == 0 ? "login only" : chosen.toString();
    }

    private static String find(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? m.group(1) : null;
    }

    /**
     * A command's output, or null when it is missing, fails or takes longer than 15 s. The output goes to a file, not
     * a pipe: reading a pipe blocks until the command ends, and a wedged emulator's adb shell never ends.
     */
    private static String run(String... command) {
        String shown = String.join(" ", command);
        shown = shown.length() > 60 ? shown.substring(0, 60) + "..." : shown;
        Path output = null;
        try {
            output = Files.createTempFile("allure-env-", ".txt");
            Process process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(output.toFile()).start();
            if (!process.waitFor(15, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                System.out.println("[Allure] '" + shown + "' did not answer in 15 s: left out of the environment");
                return null;
            }
            if (process.exitValue() != 0) {
                System.out.println("[Allure] '" + shown + "' failed (exit " + process.exitValue() + "): left out of the environment");
                return null;
            }
            return new String(Files.readAllBytes(output), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("[Allure] '" + shown + "' could not run: " + e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            if (output != null) {
                try {
                    Files.deleteIfExists(output);
                } catch (IOException ignored) {
                    // a temp file left behind is harmless
                }
            }
        }
    }
}
