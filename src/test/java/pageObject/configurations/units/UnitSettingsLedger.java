package pageObject.configurations.units;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/** Original values of the unit settings a test changed, kept on disk until they are put back. */
public final class UnitSettingsLedger {

    private static final Path FILE = Paths.get("target", "unit-settings-originals.properties");

    private UnitSettingsLedger() {
    }

    public static synchronized void remember(String label, String original) {
        Properties p = load();
        if (p.containsKey(label)) return;
        p.setProperty(label, original);
        store(p);
    }

    public static synchronized Map<String, String> pending() {
        Map<String, String> out = new LinkedHashMap<>();
        Properties p = load();
        for (String key : p.stringPropertyNames()) out.put(key, p.getProperty(key));
        return out;
    }

    public static synchronized void restored(String label) {
        Properties p = load();
        if (p.remove(label) == null) return;
        if (p.isEmpty()) {
            try {
                Files.deleteIfExists(FILE);
            } catch (IOException e) {
                throw new UncheckedIOException("The unit settings ledger could not be removed", e);
            }
        } else {
            store(p);
        }
    }

    private static Properties load() {
        Properties p = new Properties();
        if (!Files.exists(FILE)) return p;
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException e) {
            throw new UncheckedIOException("The unit settings ledger could not be read", e);
        }
        return p;
    }

    private static void store(Properties p) {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) {
                p.store(w, "Unit settings changed by tests - original values, restored after each scenario");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("The unit settings ledger could not be written", e);
        }
    }
}
