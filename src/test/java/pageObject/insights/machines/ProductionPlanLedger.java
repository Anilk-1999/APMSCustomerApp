package pageObject.insights.machines;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The production plans automation created (plan number -> Instruction, and when the plan was first listed), so that
 * freeing a slot under the 10-plan limit only ever cancels one of them.
 */
public final class ProductionPlanLedger {

    private static final Path FILE = Paths.get("target", "production-plan-ledger.txt");

    private record Entry(String instruction, String listedAt) { }

    private ProductionPlanLedger() { }

    public static synchronized void record(String number, String instruction) {
        Map<String, Entry> all = read();
        Entry before = all.get(number);
        String listedAt = before != null && !before.listedAt().isEmpty() ? before.listedAt() : LocalDateTime.now().withNano(0).toString();
        all.put(number, new Entry(instruction == null ? "" : instruction, listedAt));
        write(all);
    }

    public static synchronized void forget(String number) {
        Map<String, Entry> all = read();
        if (all.remove(number) != null) write(all);
    }

    public static synchronized boolean contains(String number) { return read().containsKey(number); }

    public static synchronized Map<String, String> entries() {
        Map<String, String> all = new LinkedHashMap<>();
        read().forEach((number, entry) -> all.put(number, entry.instruction()));
        return all;
    }

    private static Map<String, Entry> read() {
        Map<String, Entry> all = new LinkedHashMap<>();
        if (!Files.exists(FILE)) return all;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] fields = line.split("\t", -1);
                if (fields.length >= 2 && !fields[0].isEmpty()) all.put(fields[0], new Entry(fields[1], fields.length > 2 ? fields[2] : ""));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + FILE.toAbsolutePath(), e);
        }
        return all;
    }

    private static void write(Map<String, Entry> all) {
        StringBuilder text = new StringBuilder();
        all.forEach((number, entry) -> text.append(number).append('\t').append(entry.instruction().replaceAll("[\\t\\n]", " "))
                .append('\t').append(entry.listedAt()).append('\n'));
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, text.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + FILE.toAbsolutePath(), e);
        }
    }
}
