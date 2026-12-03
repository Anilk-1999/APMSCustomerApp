package utilities;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * What a run was started with, besides the module: the app environment to log in to, and extra Appium capabilities.
 * TestPilot's run settings arrive here through run-tests.ps1 (-AppEnv, -Capabilities); a run started any other way
 * gets the defaults: the Test environment and the capabilities in BaseClass.
 *
 * <ul>
 *   <li>{@code -DappEnv=Test}: a word the login footer shows for that environment (LoginPage taps until it does).</li>
 *   <li>{@code APMS_CAPABILITIES} (or {@code -Dcapabilities}): {@code name=value} pairs separated by ';' or new lines,
 *       e.g. {@code app=C:\ApkFiles\ApmsCustomer-qa.apk;newCommandTimeout=600}. An environment variable rather than a
 *       Maven -D argument, because mvn.cmd is a batch file and cmd splits a -D value at ';' and '='.</li>
 * </ul>
 * Anything outside the allowed form stops the run at once: a setting that is silently dropped would run the suite
 * against something other than what was asked for.
 */
public final class RunSettings {

    private static final Pattern ENVIRONMENT = Pattern.compile("^[A-Za-z0-9_-]{1,40}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z0-9:_.\\[\\]-]{0,79}$");
    private static final Pattern VALUE = Pattern.compile("^[A-Za-z0-9 ._:/\\\\@,+*-]{0,300}$");

    private RunSettings() {
    }

    /** The existing machine that flows check against ({@code -DtestMachine}); every flow uses the same one. */
    public static String testMachine() {
        String machine = System.getProperty("testMachine", "Quick QA APMS Production Machine").trim();
        if (machine.isEmpty()) throw new IllegalArgumentException("testMachine is empty");
        return machine;
    }

    public static String appEnvironment() {
        String env = System.getProperty("appEnv", "Test").trim();
        if (!ENVIRONMENT.matcher(env).matches()) {
            throw new IllegalArgumentException("appEnv '" + env + "' is not a plain word (letters, digits, '_' or '-')");
        }
        return env;
    }

    /** Capability name (with the appium: prefix where it has none) to value, typed: true/false and whole numbers. */
    public static Map<String, Object> extraCapabilities() {
        String raw = System.getProperty("capabilities");
        if (raw == null || raw.isBlank()) {
            raw = System.getenv("APMS_CAPABILITIES");
        }
        Map<String, Object> capabilities = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return capabilities;
        }
        for (String pair : raw.split("[;\\r\\n]+")) {
            if (pair.isBlank()) {
                continue;
            }
            int eq = pair.indexOf('=');
            String name = eq < 0 ? pair.trim() : pair.substring(0, eq).trim();
            String value = eq < 0 ? "" : pair.substring(eq + 1).trim();
            if (eq < 0 || !NAME.matcher(name).matches() || !VALUE.matcher(value).matches()) {
                throw new IllegalArgumentException("Capability '" + pair.trim() + "' is not name=value in the allowed form");
            }
            String full = name.contains(":") ? name : "appium:" + name;
            capabilities.put(full, typed(full.substring(full.indexOf(':') + 1), value));
        }
        return capabilities;
    }

    /** Capabilities Appium wants as text even when they look like numbers ("11", a numeric serial). */
    private static final java.util.Set<String> TEXT = java.util.Set.of(
            "platformVersion", "udid", "deviceName", "app", "appPackage", "appActivity", "appWaitActivity", "avd",
            "language", "locale", "orientation");

    private static Object typed(String name, String value) {
        if (TEXT.contains(name)) {
            return value;
        }
        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(value);
        }
        if (value.matches("-?\\d{1,9}")) {
            return Integer.parseInt(value);
        }
        return value;
    }
}
