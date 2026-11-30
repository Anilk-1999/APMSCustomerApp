package hmi;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The run's test data for the HMI production flow, found at run time (user, 2026-11-11: nothing hard-coded). Features
 * write placeholders such as "<team>", "<lead>", "<member 1>", "<machine>", "<unit>", "<setup type>", "<job sheet>"
 * inside their quoted values; steps pass every such value through {@link #resolve(String)}. Each value is printed once
 * ("[Data] <team> = team 2") so the report shows what the run used. Placeholders a step fills itself from the screen
 * (<time>, <duration>, <date>, <clock>) are left as they are.
 */
public final class HmiRunData {

    private static final Map<String, String> VALUES = new LinkedHashMap<>();
    private static final Pattern TOKEN = Pattern.compile("<([a-z][a-z0-9 ]*)>");

    private HmiRunData() {
    }

    public static synchronized void put(String key, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Test data <" + key + "> cannot be empty");
        }
        if (!value.equals(VALUES.get(key))) {
            VALUES.put(key, value);
            System.out.println("[Data] <" + key + "> = " + value);
        }
    }

    /**
     * Every value as key=value lines, for a run that is resumed part way ("the run's test data is read from <file>",
     * user 2026-11-19: fix a failure and go on from that step, not from the start).
     */
    public static synchronized void saveTo(java.nio.file.Path file) throws java.io.IOException {
        StringBuilder out = new StringBuilder("# HMI run data written at the end of a scenario; read back by \"the run's test data is read from\"\n");
        VALUES.forEach((k, v) -> out.append(k).append('=').append(v.replace("\n", "\\n")).append('\n'));
        java.nio.file.Files.createDirectories(file.toAbsolutePath().getParent());
        java.nio.file.Files.writeString(file, out.toString(), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static synchronized boolean has(String key) {
        return VALUES.containsKey(key);
    }

    public static synchronized String get(String key) {
        String value = VALUES.get(key);
        if (value == null) {
            throw new IllegalStateException("No test data <" + key + "> yet: the step that finds it has not run (known: " + VALUES.keySet() + ")");
        }
        return value;
    }

    /** Replaces every known <key> in the text; unknown tokens (and <time>-like ones the steps match) stay. */
    public static synchronized String resolve(String text) {
        if (text == null || text.indexOf('<') < 0) {
            return text;
        }
        Matcher m = TOKEN.matcher(text);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            String value = VALUES.get(m.group(1));
            m.appendReplacement(out, Matcher.quoteReplacement(value != null ? value : m.group()));
        }
        m.appendTail(out);
        return out.toString();
    }
}
