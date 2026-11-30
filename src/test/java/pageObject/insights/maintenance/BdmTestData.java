package pageObject.insights.maintenance;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Test data for the BDM flows: the records the preconditions set aside for the run, and the values the scenarios type
 * and expect. A record is looked for on its list first and created only when the machine has none. Every record is on
 * a machine the user set aside for Maintenance automation and carries an "AUTO BDM" Cause.
 */
public final class BdmTestData {

    private BdmTestData() { }

    public static final String MEMBER = "Anil Kumar M";
    public static final String ACTIVITY_GROUP = "act grp 123";

    // ═══════════════════════════════════════════════════════
    //  RECORDS SET ASIDE FOR THE RUN (machine -> Cause)
    // ═══════════════════════════════════════════════════════

    private static final Map<String, String> UPCOMING = new ConcurrentHashMap<>();
    private static final Map<String, String> CANCELLED = new ConcurrentHashMap<>();
    private static final Map<String, String> RESCHEDULED = new ConcurrentHashMap<>();
    private static final Map<String, String> COMPLETED = new ConcurrentHashMap<>();
    private static final Map<String, Integer> RESCHEDULES = new ConcurrentHashMap<>();

    public static String upcoming(BdmCreatePage page, String machine) {
        String cause = UPCOMING.get(machine);
        if (cause != null) return cause;
        int[] reschedules = {0};
        cause = page.findListedBdm("Upcoming", machine, lines -> (reschedules[0] = BdmCreatePage.rescheduleCountIn(lines)) < 3);
        if (cause == null) {
            cause = newBdm(page, machine);
            reschedules[0] = 0;
        }
        RESCHEDULES.put(cause, reschedules[0]);
        UPCOMING.put(machine, cause);
        return cause;
    }

    public static String cancelledToday(BdmCancelPage page, String machine) {
        String cause = CANCELLED.get(machine);
        if (cause != null) return cause;
        String today = fieldDate(LocalDate.now());
        cause = page.findListedBdm("Cancelled", machine, lines -> {
            int at = lines.indexOf("Cancelled");
            return at > 0 && lines.get(at - 1).startsWith(today);
        });
        if (cause == null) {
            cause = anyUpcoming(page, machine);
            page.cancelFromTracker(cause, "Cancelled by automation");
            usedUp(machine, cause);
        }
        CANCELLED.put(machine, cause);
        return cause;
    }

    public static String rescheduled(BdmReschedulePage page, String machine) {
        String cause = RESCHEDULED.get(machine);
        if (cause != null) return cause;
        cause = page.findListedBdm("Rescheduled", machine, lines -> true);
        if (cause == null) {
            cause = page.findListedBdm("Upcoming", machine, lines -> BdmCreatePage.rescheduleCountIn(lines) < 5);
            if (cause == null) cause = newBdm(page, machine);
            page.rescheduleFromTracker(cause, "Rescheduled by automation");
            rescheduledOnce(machine, cause);
        }
        RESCHEDULED.put(machine, cause);
        return cause;
    }

    public static String completedToday(BdmCompletionPage page, String machine) {
        String cause = COMPLETED.get(machine);
        if (cause != null) return cause;
        String today = fieldDate(LocalDate.now());
        cause = page.findListedBdm("Completed", machine, lines -> lines.size() > 1 && lines.get(1).startsWith(today));
        if (cause == null) {
            cause = anyUpcoming(page, machine);
            page.completeFromTracker(cause);
            usedUp(machine, cause);
        }
        COMPLETED.put(machine, cause);
        return cause;
    }

    public static void usedUp(String machine, String cause) {
        if (machine != null && cause != null) UPCOMING.remove(machine, cause);
    }

    public static void rescheduledOnce(String machine, String cause) {
        if (cause == null) return;
        if (RESCHEDULES.merge(cause, 1, Integer::sum) >= 3) usedUp(machine, cause);
    }

    private static String anyUpcoming(BdmCreatePage page, String machine) {
        String cause = page.findListedBdm("Upcoming", machine, lines -> true);
        return cause != null ? cause : newBdm(page, machine);
    }

    /**
     * Pool records carry their own Cause prefix and only those are reused: scenarios check the pool recipe (MEMBER,
     * ACTIVITY_GROUP, 2d 2h 2m), and other scenarios' "AUTO BDM" records carry other groups (check run 7, 2026-11-07:
     * the pool reused the new-group scenario's record and "act grp 123" was not on its view).
     */
    public static final String POOL_PREFIX = "AUTO BDM POOL ";

    private static String newBdm(BdmCreatePage page, String machine) {
        String cause = POOL_PREFIX + stamp();
        page.createScheduleBdm(machine, MEMBER, ACTIVITY_GROUP, cause);
        return cause;
    }

    // ═══════════════════════════════════════════════════════
    //  VALUES
    // ═══════════════════════════════════════════════════════

    public static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter CALENDAR_DAY = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);
    private static final Pattern IN_DAYS = Pattern.compile("^in (\\d+) days$");

    public static String newCause() { return "AUTO BDM " + stamp(); }

    public static String stamp() { return String.valueOf(System.currentTimeMillis() % 100000000); }

    public static String longText(int length) {
        StringBuilder text = new StringBuilder();
        while (text.length() < length) text.append("Breakdowns ");
        return text.substring(0, length);
    }

    public static String fieldDate(LocalDate day) { return day.format(BdmCreatePage.FIELD_DATE); }

    public static String calendarDay(LocalDate day) { return day.format(CALENDAR_DAY); }

    public static String withTime(String shown) {
        return shown.matches("\\d{2} \\w{3} \\d{4}") ? shown + " 00:00" : shown;
    }

    public static LocalDate day(String when) {
        Matcher in = IN_DAYS.matcher(when);
        if (in.matches()) return LocalDate.now().plusDays(Integer.parseInt(in.group(1)));
        return switch (when) {
            case "today", "today's", "today at the current time" -> LocalDate.now();
            case "yesterday" -> LocalDate.now().minusDays(1);
            case "tomorrow", "tomorrow's" -> LocalDate.now().plusDays(1);
            case "the day after tomorrow", "the day after tomorrow's" -> LocalDate.now().plusDays(2);
            default -> throw new IllegalArgumentException("Test setup problem, not an app defect: unknown day \"" + when + "\"");
        };
    }

    public static java.time.LocalDateTime earlierToday() {
        java.time.LocalDateTime twoHoursAgo = java.time.LocalDateTime.now().withSecond(0).withNano(0).minusHours(2);
        java.time.LocalDateTime midnight = LocalDate.now().atStartOfDay();
        return twoHoursAgo.isBefore(midnight) ? midnight : twoHoursAgo;
    }

    public static String selectedRange(String from, String to) {
        LocalDate today = java.time.LocalTime.now().getHour() < 8 ? LocalDate.now().minusDays(1) : LocalDate.now();
        LocalDate start = switch (from) {
            case "the first of this month" -> today.withDayOfMonth(1);
            case "the first of last month" -> today.minusMonths(1).withDayOfMonth(1);
            case "today" -> today;
            default -> throw new IllegalArgumentException("Test setup problem, not an app defect: unknown range start \"" + from + "\"");
        };
        LocalDate end = switch (to) {
            case "tomorrow" -> today.plusDays(1);
            case "the first of this month" -> today.withDayOfMonth(1);
            case "the first of next month" -> today.plusMonths(1).withDayOfMonth(1);
            default -> throw new IllegalArgumentException("Test setup problem, not an app defect: unknown range end \"" + to + "\"");
        };
        return fieldDate(start) + " 08:00 to " + fieldDate(end) + " 07:59";
    }
}
