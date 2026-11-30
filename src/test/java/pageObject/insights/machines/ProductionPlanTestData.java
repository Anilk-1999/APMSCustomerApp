package pageObject.insights.machines;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Test data for the Production Plan flows: the machine the user configured for them, the markers that tell an
 * automation plan from anyone else's, and the date and duration forms the app shows.
 */
public final class ProductionPlanTestData {

    private ProductionPlanTestData() { }

    /** The machine the Production Plan features run on: the run setting hmi.machine (hmi.HmiTestData), not fixed here. */
    public static final String MACHINE = hmi.HmiTestData.machine();
    public static final String PLAN_MARK = "AUTO PLAN";
    public static final String TEMPLATE_MARK = "AUTO TPL";
    public static final String PRODUCT_MARK = "AUTO PP PRD";
    public static final int PLAN_LIMIT = 10;

    public static final DateTimeFormatter FIELD = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
    public static final DateTimeFormatter CARD = DateTimeFormatter.ofPattern("dd MMM yy HH:mm", Locale.ENGLISH);
    private static final Pattern IN_DAYS = Pattern.compile("^in (\\d+) days$");

    public static String stamp() { return String.valueOf(System.currentTimeMillis() % 100000000); }

    public static String newInstruction() { return PLAN_MARK + " " + stamp(); }

    public static String newTemplateName() { return TEMPLATE_MARK + " " + stamp(); }

    public static String newProductName() { return PRODUCT_MARK + " " + stamp(); }

    public static String marked(String mark, int length) {
        StringBuilder text = new StringBuilder(mark).append(' ').append(stamp()).append('-');
        while (text.length() < length) text.append("Production-plan-text-");
        return text.substring(0, length);
    }

    public static String plain(int length) {
        StringBuilder text = new StringBuilder();
        while (text.length() < length) text.append("Template-description-");
        return text.substring(0, length);
    }

    public static LocalDate day(String when) {
        Matcher in = IN_DAYS.matcher(when);
        if (in.matches()) return LocalDate.now().plusDays(Integer.parseInt(in.group(1)));
        return switch (when) {
            case "today" -> LocalDate.now();
            case "tomorrow" -> LocalDate.now().plusDays(1);
            default -> throw new IllegalArgumentException("Unknown day \"" + when + "\"");
        };
    }

    public static LocalDateTime at(String when, String time) {
        return LocalDateTime.of(day(when), LocalTime.parse(time));
    }

    public static String fieldValue(LocalDateTime at) { return at.withSecond(0).format(FIELD); }

    public static String cardValue(LocalDateTime at) { return at.format(CARD); }

    public static LocalDateTime fromField(String shown) { return LocalDateTime.parse(shown.trim(), FIELD); }

    public static String duration(LocalDateTime start, LocalDateTime end) {
        Duration d = Duration.between(start, end);
        if (d.toDays() > 0) return d.toDays() + "d " + d.toHoursPart() + "h" + (d.toMinutesPart() > 0 ? " " + d.toMinutesPart() + "m" : "");
        long hours = d.toHours();
        long minutes = d.toMinutesPart();
        StringBuilder text = new StringBuilder();
        if (hours > 0) text.append(hours).append("h ");
        if (minutes > 0) text.append(minutes).append("m ");
        return text.append(d.toSecondsPart()).append('s').toString();
    }
}
