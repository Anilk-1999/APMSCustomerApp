package hmi;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The run's settings for the HMI, its machine and its PLC - nothing of it is fixed in code. A setting is read from, in
 * this order: -D&lt;key&gt;, the git-ignored hmi-setup.local.properties in the project folder (switch the HMI, machine or PLC
 * there), and the committed defaults src/test/resources/hmi/hmi-settings.properties (so a fresh clone runs). Secrets
 * (the engineer's mobile number) are never in the committed file.
 */
public final class HmiTestData {

    private static final Path LOCAL_FILE = Paths.get("hmi-setup.local.properties");
    private static final String DEFAULTS = "/hmi/hmi-settings.properties";

    private HmiTestData() {
    }

    /** A setting by its key (e.g. "plc.ip"); fails naming the key and where it can be set when it is nowhere. */
    public static String setting(String key) {
        String value = firstNonBlank(System.getProperty(key), local().getProperty(key), defaults().getProperty(key));
        if (value == null) {
            throw new IllegalStateException("No HMI setting \"" + key + "\": set -D" + key + ", " + key + " in " + LOCAL_FILE.toAbsolutePath()
                    + " or in src/test/resources" + DEFAULTS);
        }
        return value;
    }

    public static String machine() {
        return setting("hmi.machine");
    }

    public static String plcIp() {
        return setting("plc.ip");
    }

    /**
     * The settings a feature uses as &lt;placeholders&gt;: the machine, its unit and client, the PLC connection and registers
     * (the write registers after the machine base follow the HMI's own layout: run-enable +0, tower lamps red, yellow,
     * green +1..+3, buzzer +4), and the stop reason the journey picks.
     */
    public static Map<String, String> placeholders() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("machine", machine());
        values.put("unit", setting("app.unit"));
        values.put("client", setting("app.client"));
        values.put("plc protocol", setting("plc.protocol"));
        values.put("plc ip", plcIp());
        values.put("plc port", setting("plc.port"));
        values.put("plc unit", setting("plc.unit"));
        int base = Integer.parseInt(setting("plc.machineWriteBase"));
        values.put("machine write base", String.valueOf(base));
        values.put("tower lamp red", String.valueOf(base + 1));
        values.put("tower lamp yellow", String.valueOf(base + 2));
        values.put("tower lamp green", String.valueOf(base + 3));
        values.put("buzzer", String.valueOf(base + 4));
        values.put("actuator write base", setting("plc.actuatorWriteBase"));
        values.put("machine state register", setting("plc.machineStateRegister"));
        values.put("production count register", setting("plc.productionCountRegister"));
        values.put("reject count register", setting("plc.rejectCountRegister"));
        values.put("health start register", setting("plc.healthStartRegister"));
        values.put("word order", setting("plc.wordOrder"));
        values.put("ip with no plc", setting("plc.ipWithNoPlc"));
        values.put("stop reason", setting("journey.stopReason"));
        return values;
    }

    public static String engineerMobile() {
        String mobile = firstNonBlank(System.getenv("APMS_HMI_ENGINEER_MOBILE"), System.getProperty("hmi.engineerMobile"), local().getProperty("engineer.mobile"));
        if (mobile == null) {
            throw new IllegalStateException("No engineer mobile number for the HMI login: set APMS_HMI_ENGINEER_MOBILE, -Dhmi.engineerMobile"
                    + " or engineer.mobile in " + LOCAL_FILE.toAbsolutePath() + " (never in git)");
        }
        String digits = mobile.replaceAll("\\D", "");
        if (digits.length() != 10) {
            throw new IllegalStateException("The engineer mobile number must have 10 digits, it has " + digits.length());
        }
        return digits;
    }

    public static String formatted(String tenDigits) {
        return tenDigits.substring(0, 5) + " " + tenDigits.substring(5);
    }

    public static String randomUnregisteredMobile() {
        String engineer = engineerMobile();
        String random;
        do {
            random = "9" + String.format("%09d", ThreadLocalRandom.current().nextLong(1_000_000_000L));
        } while (random.equals(engineer));
        return random;
    }

    private static Properties local() {
        Properties properties = new Properties();
        if (!Files.isRegularFile(LOCAL_FILE)) {
            return properties;
        }
        try (InputStream in = Files.newInputStream(LOCAL_FILE)) {
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + LOCAL_FILE.toAbsolutePath() + ": " + e.getMessage(), e);
        }
        return properties;
    }

    private static Properties defaults() {
        Properties properties = new Properties();
        try (InputStream in = HmiTestData.class.getResourceAsStream(DEFAULTS)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the classpath resource " + DEFAULTS + ": " + e.getMessage(), e);
        }
        return properties;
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
