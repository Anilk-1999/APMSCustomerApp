package pageObject.insights.reports;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * The ranges a report popup shows, as the app writes them: a shift day runs from 08:00 to 07:59 the next morning, so a
 * range of days D1..D2 reads "D1 08:00 to D2+1 07:59" ("25 Aug 26 08:00 to 24 Nov 26 07:59"). The day the clock is in
 * is the shift day that started at the last 08:00. The presets, as the app showed them on 2026-11-23 and -24:
 * Today, Yesterday, This week (from Monday), Last week (Monday to Sunday), This month, Last month, Last 90 days (today
 * and the 90 days before it) and, in App Usage and MIS, Last 3 months (today and the 89 days before it).
 */
public final class ReportRanges {

    private static final DateTimeFormatter SHOWN = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
    private static final LocalTime SHIFT_START = LocalTime.of(8, 0);

    private ReportRanges() {
    }

    /** The shift day the clock is in. */
    public static LocalDate shiftDay(LocalDateTime now) {
        return now.toLocalTime().isBefore(SHIFT_START) ? now.toLocalDate().minusDays(1) : now.toLocalDate();
    }

    /** The range of the days from..to as the popup shows it. */
    public static String shown(LocalDate from, LocalDate to) {
        return from.format(SHOWN) + " 08:00 to " + to.plusDays(1).format(SHOWN) + " 07:59";
    }

    /** The range a preset sets at that moment, or null for a preset these rules do not know. */
    public static String preset(String label, LocalDateTime now) {
        LocalDate day = shiftDay(now);
        LocalDate monday = day.with(DayOfWeek.MONDAY);
        return switch (label) {
            case "Today" -> shown(day, day);
            case "Yesterday" -> shown(day.minusDays(1), day.minusDays(1));
            case "This week" -> shown(monday, day);
            case "Last week" -> shown(monday.minusWeeks(1), monday.minusDays(1));
            case "This month" -> shown(day.withDayOfMonth(1), day);
            case "Last month" -> shown(day.withDayOfMonth(1).minusMonths(1), day.withDayOfMonth(1).minusDays(1));
            case "Last 90 days" -> shown(day.minusDays(90), day);
            case "Last 3 months" -> shown(day.minusDays(89), day);
            case "This year" -> shown(day.withDayOfYear(1), day);
            default -> null;
        };
    }
}
