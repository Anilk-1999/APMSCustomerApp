package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The machine's downtime sessions as the customer app's Downtime Summary lists them, and the user's rules for them
 * (2026-11-19, docs/feature-notes/HmiSessionSequences.md). A card reads "#\n<id>\n<HH:mm> - <HH:mm>\n<status>[\n<product>]
 * \n<duration>[\n<label> Reason\n: <reason>][\n<setup type>\n(<allocated>)...]". The list is newest first; every list
 * here is oldest first (the user reads it from the bottom up).
 */
public final class DowntimeSessions {

    private DowntimeSessions() {
    }

    /**
     * One session card. Times are the card's "HH:mm"; the duration is the card's text ("6h 6m 49s", "52s", "0s"). marks:
     * the lines a card shows between its number and its times (2026-11-22: "Image Required" on Stopped #394 of 17 Nov).
     */
    public record Session(String id, String status, String start, String end, String product, String duration,
                          String reasonLabel, String reason, String setupType, List<String> icons, List<String> marks) {

        public int seconds() {
            return DowntimeSessions.seconds(duration);
        }

        /** The session still going: its card reads "# Live" and "<start> - In Progress". */
        public boolean live() {
            return end.equals(IN_PROGRESS);
        }

        /** Who it is across reads: its number; the live one (no number yet) by its status and start. */
        public String key() {
            return id.chars().allMatch(Character::isDigit) && !id.isEmpty() ? status + "#" + id : status + "@" + start;
        }

        public boolean hasChangeoverIcon() {
            return icons.stream().anyMatch(i -> i.endsWith("Changeover"));
        }

        /** "Waiting #910 12:10-12:34 (23m 57s)". */
        public String label() {
            return status + " #" + id + " " + start + "-" + end + " (" + duration + ")";
        }
    }

    public static final String IN_PROGRESS = "In Progress";
    private static final Pattern TIMES = Pattern.compile("(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2}|In Progress)");
    private static final Pattern DURATION = Pattern.compile("(?:(\\d+)h)?\\s*(?:(\\d+)m)?\\s*(?:(\\d+)s)?");
    private static final Pattern REASON_LABEL = Pattern.compile("(.+?) Reason\\s*(?::\\s*(.*))?");

    /** True for a duration text the app writes: "6h 6m 49s", "6h 9m", "23m 57s", "0s". */
    public static boolean isDuration(String text) {
        String t = text.trim();
        return !t.isEmpty() && DURATION.matcher(t).matches() && t.matches(".*\\d.*");
    }

    /** "6h 6m 49s" -> 22009 seconds. */
    public static int seconds(String duration) {
        Matcher m = DURATION.matcher(duration.trim());
        if (duration.isBlank() || !m.matches()) {
            throw new IllegalArgumentException("Not a duration: \"" + duration + "\"");
        }
        int h = m.group(1) == null ? 0 : Integer.parseInt(m.group(1));
        int min = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
        int s = m.group(3) == null ? 0 : Integer.parseInt(m.group(3));
        return h * 3600 + min * 60 + s;
    }

    /** 22009 -> "6h 6m 49s" (the app leaves out a zero hour; a zero minute inside hours is kept as "0m"). */
    public static String text(int seconds) {
        int h = seconds / 3600, m = seconds % 3600 / 60, s = seconds % 60;
        if (h > 0) return h + "h " + m + "m " + s + "s";
        if (m > 0) return m + "m " + s + "s";
        return s + "s";
    }

    /** Minutes since midnight of "HH:mm". */
    public static int minuteOfDay(String hhmm) {
        String[] p = hhmm.trim().split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    /** Minutes from the range's start ("08:00") to "HH:mm", past midnight included (the range runs to 07:59 the next day). */
    public static int minuteInRange(String hhmm, String rangeStart) {
        return Math.floorMod(minuteOfDay(hhmm) - minuteOfDay(rangeStart), 24 * 60);
    }

    /** A card's merged description read into a session; the icons come from the card's own picture nodes. */
    public static Session parse(String desc, List<String> icons) {
        List<String> lines = new ArrayList<>(Arrays.stream(desc.split("\n")).map(String::trim).filter(l -> !l.isEmpty()).toList());
        if (!lines.isEmpty() && lines.get(0).equals("#")) lines.remove(0);
        if (lines.size() < 3) throw new IllegalArgumentException("Not a session card: \"" + desc.replace("\n", " | ") + "\"");
        String id = lines.get(0).replaceFirst("^#\\s*", "");
        // a mark such as "Image Required" can stand between the number and the times
        int t = 1;
        while (t < lines.size() && t <= 3 && !TIMES.matcher(lines.get(t)).matches()) t++;
        if (t >= lines.size() || !TIMES.matcher(lines.get(t)).matches()) {
            throw new IllegalArgumentException("Session card #" + id + " has no \"HH:mm - HH:mm\": " + desc.replace("\n", " | "));
        }
        List<String> marks = List.copyOf(lines.subList(1, t));
        Matcher times = TIMES.matcher(lines.get(t));
        times.matches();
        lines.subList(1, t).clear();
        String status = lines.get(2);
        int d = 3;
        while (d < lines.size() && !isDuration(lines.get(d))) d++;
        if (d == lines.size()) throw new IllegalArgumentException("Session card #" + id + " has no duration: " + desc.replace("\n", " | "));
        String product = String.join(" ", lines.subList(3, d));
        String reasonLabel = "", reason = "", setupType = "";
        for (int i = d + 1; i < lines.size(); i++) {
            Matcher r = REASON_LABEL.matcher(lines.get(i));
            if (r.matches() && reasonLabel.isEmpty()) {
                reasonLabel = r.group(1).trim();
                String inline = r.group(2) == null ? "" : r.group(2).trim();
                reason = !inline.isEmpty() ? inline : i + 1 < lines.size() ? lines.get(i + 1).replaceFirst("^:\\s*", "").trim() : "";
                i++;
            } else if (setupType.isEmpty() && "Setup".equals(status) && !lines.get(i).startsWith("(")) {
                setupType = lines.get(i);
            }
        }
        return new Session(id, status, times.group(1), times.group(2), product, lines.get(d), reasonLabel, reason, setupType, List.copyOf(icons), marks);
    }

    // ═══════════════════════════════════════════════════════
    //  THE USER'S ORDER RULES
    // ═══════════════════════════════════════════════════════

    public static final String ANY_STATUS = "Any status";

    /** Which status may follow which: rows "From | To, To" (the feature's Background table). */
    public static final class Rules {
        private final Map<String, Set<String>> next = new LinkedHashMap<>();
        private final Set<String> fromAny = new LinkedHashSet<>();
        private String anyToStatus = "";
        private String anyToReason = "";
        private boolean sameAfterChangeover;

        public void allow(String from, String toList) {
            Set<String> to = new LinkedHashSet<>(Arrays.stream(toList.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
            if (ANY_STATUS.equalsIgnoreCase(from.trim())) fromAny.addAll(to);
            else next.computeIfAbsent(from.trim(), k -> new LinkedHashSet<>()).addAll(to);
        }

        public void allowFromAnyWithReason(String status, String reason) {
            anyToStatus = status;
            anyToReason = reason;
        }

        public void allowSameAfterChangeover() {
            sameAfterChangeover = true;
        }

        public boolean isEmpty() {
            return next.isEmpty() && fromAny.isEmpty();
        }

        /** Null when "later" may follow "earlier", else why not. */
        public String violation(Session earlier, Session later) {
            if (earlier.status().equals(later.status())) {
                if (sameAfterChangeover && earlier.hasChangeoverIcon()) return null;
                return earlier.label() + " is followed by " + later.label() + ": the same status again without a changeover icon on "
                        + earlier.label() + " (its icons: " + earlier.icons() + ")";
            }
            if (fromAny.contains(later.status())) return null;
            if (!anyToStatus.isEmpty() && anyToStatus.equals(later.status()) && anyToReason.equals(later.reason())) return null;
            Set<String> allowed = next.get(earlier.status());
            if (allowed == null) return earlier.label() + " is followed by " + later.label() + ": the rules name no status that may follow \"" + earlier.status() + "\"";
            if (allowed.contains(later.status())) return null;
            return earlier.label() + " is followed by " + later.label() + ": after \"" + earlier.status() + "\" only " + allowed
                    + (fromAny.isEmpty() ? "" : " or " + fromAny) + " may come";
        }
    }

    /** Every pair that breaks the rules, oldest first. */
    public static List<String> orderViolations(List<Session> oldestFirst, Rules rules) {
        List<String> out = new ArrayList<>();
        for (int i = 1; i < oldestFirst.size(); i++) {
            String v = rules.violation(oldestFirst.get(i - 1), oldestFirst.get(i));
            if (v != null) out.add(v);
        }
        return out;
    }

    /** Every place where a session does not start at the minute the one below it ended (a gap or an overlap = data loss). */
    public static List<String> gaps(List<Session> oldestFirst) {
        return gaps(oldestFirst, java.util.Set.of());
    }

    /**
     * As {@link #gaps(List)}, where a session ending at a shift's end ("19:59" of "Morning Shift (08:00 to 19:59)", that
     * is 19:59:59) is followed on by one starting the next minute ("20:00") - the shift change splits the session there
     * (2026-11-19: Log Off #930 19:48-19:59, Log Off #931 20:00-20:01).
     */
    public static List<String> gaps(List<Session> oldestFirst, java.util.Set<String> shiftEnds) {
        List<String> out = new ArrayList<>();
        // gap or overlap is judged from the oldest session's start, so an end past midnight ("07:59" the next morning)
        // counts as later than an afternoon start (2026-11-19: Stopped #440 13:58-07:59 then Waiting #923 14:06)
        String base = oldestFirst.isEmpty() ? "00:00" : oldestFirst.get(0).start();
        for (int i = 1; i < oldestFirst.size(); i++) {
            Session a = oldestFirst.get(i - 1), b = oldestFirst.get(i);
            boolean atShiftEnd = shiftEnds.contains(a.end()) && (minuteOfDay(a.end()) + 1) % 1440 == minuteOfDay(b.start());
            if (a.live() || !(a.end().equals(b.start()) || atShiftEnd)) {
                boolean overlap = !a.live() && minuteInRange(b.start(), base) < minuteInRange(a.end(), base);
                out.add(a.label() + " ended at " + a.end() + " but the next, " + b.label() + ", started at " + b.start()
                        + (a.live() ? " (the earlier one is still live)" : overlap ? " (they overlap)" : " (a gap)"));
            }
        }
        return out;
    }

    /**
     * Every session whose duration does not fit between its start and end minute: the card's times have no seconds, so a
     * duration of d seconds fits a span of s minutes when (s - 1) * 60 <= d < (s + 1) * 60 (and a 0-minute span holds under
     * a minute). A 0-second session can cross a minute (2026-11-19: Waiting #1015 20:32-20:33, 0s).
     */
    public static List<String> durationMismatches(List<Session> sessions, String rangeStart) {
        List<String> out = new ArrayList<>();
        for (Session s : sessions) {
            if (s.live()) continue;
            int span = minuteInRange(s.end(), rangeStart) - minuteInRange(s.start(), rangeStart);
            int d = s.seconds();
            boolean fits = span <= 0 ? span == 0 && d < 60 : d >= (span - 1) * 60 && d < (span + 1) * 60;
            if (!fits) out.add(s.label() + ": " + span + " minute(s) from start to end, but it reads " + s.duration());
        }
        return out;
    }

    /** Total seconds of the sessions of one status. */
    public static int total(List<Session> sessions, String status) {
        return sessions.stream().filter(s -> s.status().equals(status)).mapToInt(Session::seconds).sum();
    }

    /**
     * Whether a status card's duration shows the total: a card under an hour reads "Xm Ys" exactly; from an hour on it
     * reads "Xh Ym" without seconds, so the total must fall in that minute.
     */
    public static boolean cardShows(String cardDuration, int totalSeconds) {
        int card = seconds(cardDuration);
        boolean noSeconds = cardDuration.contains("h") && !cardDuration.contains("s");
        return noSeconds ? totalSeconds / 60 == card / 60 : totalSeconds == card;
    }
}
