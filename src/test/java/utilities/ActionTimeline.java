package utilities;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

/**
 * Every action of a run on one timeline (user, 2026-11-12: evidence, not guesses, about where the time goes): when it
 * started and ended, what it was (a wait and whether it ran out, a screen read, a tap or drag, an HMI command, an adb
 * command), the page-object method and the step definition that made it, and the Cucumber step it belongs to.
 *
 * Waits poll by reading the screen, so actions nest: each entry carries its depth, and the per-step totals count the
 * outermost ones only. Time inside a step that no entry covers is the framework's own (Java between the calls).
 * At the end of the run: target/timeline/timeline-<time>.csv and an analysis per step printed to the log.
 */
public final class ActionTimeline {

    public record Entry(String thread, long startMs, long endMs, int depth, String kind, String what, String caller, String step) {
        long ms() {
            return endMs - startMs;
        }
    }

    private static final List<Entry> ENTRIES = new CopyOnWriteArrayList<>();
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final List<String[]> STEPS = new CopyOnWriteArrayList<>(); // step text, start, end
    private static volatile String step = "";
    private static volatile long stepStart;
    private static volatile boolean hooked;

    private ActionTimeline() {
    }

    /** Called by reporting.StepTiming when a Cucumber step starts and ends. */
    public static void stepStarted(String text) {
        step = text;
        stepStart = System.currentTimeMillis();
        installReport();
    }

    public static void stepFinished(String text) {
        STEPS.add(new String[] {text, String.valueOf(stepStart), String.valueOf(System.currentTimeMillis())});
        step = "";
    }

    public static <T> T time(String kind, String what, Supplier<T> action) {
        long start = System.currentTimeMillis();
        int depth = DEPTH.get();
        DEPTH.set(depth + 1);
        try {
            return action.get();
        } finally {
            DEPTH.set(depth);
            add(start, System.currentTimeMillis(), depth, kind, what);
        }
    }

    public static void run(String kind, String what, Runnable action) {
        ActionTimeline.<Void>time(kind, what, () -> {
            action.run();
            return null;
        });
    }

    /** An action measured by its caller (a wait that already keeps its own start time). */
    public static void record(String kind, String what, long startMs) {
        add(startMs, System.currentTimeMillis(), DEPTH.get(), kind, what);
    }

    /** Lets a caller that measures by hand nest the actions it makes under its own entry. */
    public static int enter() {
        int depth = DEPTH.get();
        DEPTH.set(depth + 1);
        return depth;
    }

    public static void leave(int depth) {
        DEPTH.set(depth);
    }

    private static void add(long start, long end, int depth, String kind, String what) {
        installReport();
        ENTRIES.add(new Entry(Thread.currentThread().getName(), start, end, depth, kind, what == null ? "" : what.replace('\n', ' '), caller(), step));
    }

    /** "PageClass.method <- StepsClass.method": the page object and the step definition on the stack. */
    private static String caller() {
        return StackWalker.getInstance().walk(frames -> {
            String page = null, steps = null;
            for (StackWalker.StackFrame f : (Iterable<StackWalker.StackFrame>) frames::iterator) {
                String c = f.getClassName();
                String shortName = c.substring(c.lastIndexOf('.') + 1) + "." + f.getMethodName();
                if (page == null && (c.startsWith("pageObject.") || c.startsWith("hmi.Hmi") && !c.equals("hmi.HmiDevice"))) page = shortName;
                if (steps == null && (c.startsWith("StepDefinitions.") || c.startsWith("hooks."))) steps = shortName;
                if (page != null && steps != null) break;
            }
            return (page == null ? "-" : page) + " <- " + (steps == null ? "-" : steps);
        });
    }

    private static void installReport() {
        if (hooked) return;
        synchronized (ActionTimeline.class) {
            if (hooked) return;
            hooked = true;
            Runtime.getRuntime().addShutdownHook(new Thread(ActionTimeline::report));
        }
    }

    private static volatile boolean reported;

    /**
     * Writes the CSV and the analysis (target/timeline/timeline-<time>.csv and .txt) and prints the analysis. Called by
     * reporting.StepTiming when the Cucumber run finishes: surefire does not capture what a shutdown hook prints, so the
     * shutdown hook is only the fallback for a run that never finished.
     */
    public static synchronized void report() {
        if (reported || ENTRIES.isEmpty()) return;
        reported = true;
        long t0 = ENTRIES.stream().mapToLong(Entry::startMs).min().orElse(0);
        Path file = Paths.get("target", "timeline", "timeline-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".csv");
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                w.write("start_s,end_s,ms,depth,thread,kind,what,caller,step\n");
                for (Entry e : ENTRIES) {
                    w.write(String.format(java.util.Locale.ROOT, "%.3f,%.3f,%d,%d,%s,%s,\"%s\",\"%s\",\"%s\"%n", (e.startMs() - t0) / 1000.0, (e.endMs() - t0) / 1000.0,
                            e.ms(), e.depth(), e.thread(), e.kind(), e.what().replace("\"", "'"), e.caller(), e.step().replace("\"", "'")));
                }
            }
        } catch (IOException e) {
            System.out.println("[Timeline] could not write " + file + ": " + e.getMessage());
        }
        StringBuilder out = new StringBuilder("\n[Timeline] where each step's time went (outermost actions; idle = time no action covers) - " + file + "\n");
        out.append(String.format("%8s %8s %8s %8s %8s %8s %6s  step%n", "step s", "wait s", "read s", "tap s", "hmi s", "idle s", "t/out"));
        String main = ENTRIES.get(0).thread();
        for (String[] s : STEPS) {
            long a = Long.parseLong(s[1]), b = Long.parseLong(s[2]);
            if (b - a < 3000) continue;
            Map<String, Long> by = new LinkedHashMap<>();
            long covered = 0;
            int timeouts = 0;
            for (Entry e : ENTRIES) {
                if (!e.thread().equals(main) || e.depth() != 0 || e.startMs() < a || e.endMs() > b + 50) continue;
                String group = e.kind().startsWith("wait") ? "wait" : e.kind().startsWith("hmi") ? "hmi" : e.kind().startsWith("read") ? "read" : "tap";
                by.merge(group, e.ms(), Long::sum);
                covered += e.ms();
                if (e.kind().equals("wait-timeout")) timeouts++;
            }
            out.append(String.format(java.util.Locale.ROOT, "%8.1f %8.1f %8.1f %8.1f %8.1f %8.1f %6d  %s%n", (b - a) / 1000.0, by.getOrDefault("wait", 0L) / 1000.0,
                    by.getOrDefault("read", 0L) / 1000.0, by.getOrDefault("tap", 0L) / 1000.0, by.getOrDefault("hmi", 0L) / 1000.0,
                    Math.max(0, b - a - covered) / 1000.0, timeouts, s[0].length() > 110 ? s[0].substring(0, 110) : s[0]));
        }
        List<Entry> slow = new ArrayList<>(ENTRIES.stream().filter(e -> e.thread().equals(main) && e.depth() == 0 && e.ms() >= 3000).toList());
        slow.sort(Comparator.comparingLong(Entry::ms).reversed());
        out.append("\n[Timeline] the slowest single actions (3 s or more)\n");
        for (Entry e : slow.subList(0, Math.min(40, slow.size()))) {
            out.append(String.format(java.util.Locale.ROOT, "%7.1fs %-12s %-60s %s  | step: %s%n", e.ms() / 1000.0, e.kind(),
                    e.what().length() > 60 ? e.what().substring(0, 60) : e.what(), e.caller(), e.step().length() > 70 ? e.step().substring(0, 70) : e.step()));
        }
        try {
            Files.writeString(Paths.get(file.toString().replace(".csv", ".txt")), out);
        } catch (IOException e) {
            out.append("[Timeline] could not write the analysis file: ").append(e.getMessage()).append('\n');
        }
        System.out.println(out);
    }
}
