package utilities;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Records where the suite SPENDS its waiting, so slowness is measured rather than guessed.
 *
 * A long timeout costs nothing when the element is already there — only waits that run to the end
 * are expensive, and they are invisible in a green run. One of them (a 10s lookup for an id the
 * Select Machines sheet does not publish) was costing 10s on every submit of that sheet, and no
 * amount of reading the code made it obvious.
 *
 * Every wait reports here; at the end of the run the locators that burned the most time print
 * once, worst first, with how many of their calls timed out.
 */
public final class WaitBudget {

    private WaitBudget() { }

    private static final class Spend {
        final AtomicLong calls    = new AtomicLong();
        final AtomicLong millis   = new AtomicLong();
        final AtomicLong timeouts = new AtomicLong();
    }

    private static final Map<String, Spend> SPEND = new ConcurrentHashMap<>();
    private static volatile boolean reportInstalled = false;

    public static void record(String locator, long millis, boolean timedOut) {
        if (locator == null) return;
        installReport();
        Spend spend = SPEND.computeIfAbsent(shorten(locator), key -> new Spend());
        spend.calls.incrementAndGet();
        spend.millis.addAndGet(millis);
        if (timedOut) spend.timeouts.incrementAndGet();
    }

    private static String shorten(String locator) {
        String text = locator.replace(System.lineSeparator(), " ").trim();
        return text.length() <= 90 ? text : text.substring(0, 90) + "...";
    }

    private static void installReport() {
        if (reportInstalled) return;
        synchronized (WaitBudget.class) {
            if (reportInstalled) return;
            reportInstalled = true;
            Runtime.getRuntime().addShutdownHook(new Thread(WaitBudget::print));
        }
    }

    public static void print() {
        if (SPEND.isEmpty()) return;
        StringBuilder out = new StringBuilder();
        out.append(System.lineSeparator());
        out.append("[WaitBudget] where this run spent its waiting (worst first)");
        out.append(System.lineSeparator());
        out.append(String.format("%9s %7s %9s %9s  locator%n", "total", "calls", "timeouts", "avg"));
        SPEND.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue().millis.get(), a.getValue().millis.get()))
                .limit(25)
                .forEach(entry -> {
                    Spend spend = entry.getValue();
                    long calls = Math.max(1, spend.calls.get());
                    out.append(String.format("%8.1fs %7d %9d %8dms  %s%n",
                            spend.millis.get() / 1000.0, spend.calls.get(), spend.timeouts.get(),
                            spend.millis.get() / calls, entry.getKey()));
                });
        System.out.print(out);
    }
}
