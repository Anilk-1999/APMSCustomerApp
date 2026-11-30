package pageObject.configurations.reasons;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReasonLedger {

    private static final Path FILE = Paths.get("target", "reason-ledger.txt");
    private static final String CLAIM = "?";
    private static final String QUEUED = "-";

    private static final long QUEUE_LIMIT_MS = 10 * 60 * 1000L;

    private ReasonLedger() {
    }

    public static synchronized void record(String id, String name) {
        Map<String, String> all = read();
        all.remove(CLAIM + name);
        all.put(id, name);
        write(all);
    }

    public static synchronized void claim(String name) {
        Map<String, String> all = read();
        all.put(CLAIM + name, name);
        write(all);
    }

    public static synchronized void forgetClaim(String name) {
        forget(CLAIM + name);
    }

    public static synchronized List<String> claims() {
        List<String> names = new ArrayList<>();
        read().forEach((key, name) -> {
            if (key.startsWith(CLAIM)) names.add(name);
        });
        return names;
    }

    public static synchronized void deleteQueued(String id, String name) {
        Map<String, String> all = read();
        all.remove(id);
        all.put(QUEUED + id + "@" + System.currentTimeMillis(), name);
        write(all);
    }

    public static synchronized void deleteProcessed(String id) {
        Map<String, String> all = read();
        if (all.keySet().removeIf(key -> key.startsWith(QUEUED + id + "@"))) write(all);
    }

    public static synchronized Map<String, String> queuedDeletes() {
        Map<String, String> all = read();
        Map<String, String> queued = new LinkedHashMap<>();
        long now = System.currentTimeMillis();
        boolean pruned = all.entrySet().removeIf(e -> e.getKey().startsWith(QUEUED)
                && now - Long.parseLong(e.getKey().substring(e.getKey().indexOf('@') + 1)) > QUEUE_LIMIT_MS);
        if (pruned) write(all);
        all.forEach((key, name) -> {
            if (key.startsWith(QUEUED)) queued.put(key.substring(QUEUED.length(), key.indexOf('@')), name);
        });
        return queued;
    }

    public static synchronized void forget(String id) {
        Map<String, String> all = read();
        if (all.remove(id) != null) write(all);
    }

    public static synchronized boolean owns(String id) {
        return isReasonId(id) && read().containsKey(id);
    }

    public static synchronized Map<String, String> entries() {
        Map<String, String> ids = read();
        ids.keySet().removeIf(key -> !isReasonId(key));
        return ids;
    }

    private static boolean isReasonId(String key) {
        return !key.startsWith(CLAIM) && !key.startsWith(QUEUED);
    }

    private static Map<String, String> read() {
        Map<String, String> all = new LinkedHashMap<>();
        if (!Files.exists(FILE)) return all;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                int tab = line.indexOf('\t');
                if (tab > 0) all.put(line.substring(0, tab), line.substring(tab + 1));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
        return all;
    }

    private static void write(Map<String, String> all) {
        List<String> lines = new ArrayList<>();
        all.forEach((id, name) -> lines.add(id + "\t" + name));
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + FILE, e);
        }
    }
}
