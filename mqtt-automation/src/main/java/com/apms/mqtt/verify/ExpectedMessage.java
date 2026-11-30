package com.apms.mqtt.verify;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A notification message as a feature writes it. Every word must be equal, except four placeholders:
 * <ul>
 *   <li>{time}: the minute of the event's publish (or the next minute, when the backend took longer),</li>
 *   <li>{previous publish time}: the same for the publish before it (the state the machine was put in),</li>
 *   <li>{date at time}: the publish minute as Operator Changeover writes it, "2026-11-03 at 12:32",</li>
 *   <li>{duration}: a duration such as 0h:0m:7s.</li>
 * </ul>
 */
public final class ExpectedMessage {

    private static final DateTimeFormatter MESSAGE_TIME = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_AT_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("HH:mm");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(time|previous publish time|date at time|duration)}");
    private static final String DURATION = "[0-9]+h:[0-9]+m:[0-9]+s";

    private final String text;
    private final LocalDateTime publishedAt;
    private final LocalDateTime previousPublishAt;

    private ExpectedMessage(String text, LocalDateTime publishedAt, LocalDateTime previousPublishAt) {
        this.text = text;
        this.publishedAt = publishedAt;
        this.previousPublishAt = previousPublishAt;
    }

    /** {@code previousPublishAt} may be null when the text does not use {previous publish time}. */
    public static ExpectedMessage of(String text, LocalDateTime publishedAt, LocalDateTime previousPublishAt) {
        if (text.contains("{previous publish time}") && previousPublishAt == null) {
            throw new IllegalStateException("The message uses {previous publish time}, but nothing was published before the event");
        }
        return new ExpectedMessage(text, publishedAt, previousPublishAt);
    }

    public boolean matches(String actual) {
        return pattern().matcher(actual).matches();
    }

    /** The expected text as a person reads it: "{time}" becomes "26-Oct-2026 17:49 (or 17:50)". */
    public String readable() {
        return replace(m -> switch (m) {
            case "time" -> either(publishedAt, MESSAGE_TIME);
            case "previous publish time" -> either(previousPublishAt, MESSAGE_TIME);
            case "date at time" -> either(publishedAt, DATE_AT_TIME);
            default -> "<h>h:<m>m:<s>s";
        }, false);
    }

    private Pattern pattern() {
        return Pattern.compile(replace(m -> switch (m) {
            case "time" -> minutes(publishedAt, MESSAGE_TIME);
            case "previous publish time" -> minutes(previousPublishAt, MESSAGE_TIME);
            case "date at time" -> minutes(publishedAt, DATE_AT_TIME);
            default -> DURATION;
        }, true));
    }

    private String replace(java.util.function.Function<String, String> placeholder, boolean quoteText) {
        StringBuilder out = new StringBuilder();
        Matcher m = PLACEHOLDER.matcher(text);
        int last = 0;
        while (m.find()) {
            String literal = text.substring(last, m.start());
            out.append(quoteText ? Pattern.quote(literal) : literal).append(placeholder.apply(m.group(1)));
            last = m.end();
        }
        String rest = text.substring(last);
        return out.append(quoteText ? Pattern.quote(rest) : rest).toString();
    }

    private static String minutes(LocalDateTime at, DateTimeFormatter form) {
        return "(" + Pattern.quote(at.format(form)) + "|" + Pattern.quote(at.plusMinutes(1).format(form)) + ")";
    }

    private static String either(LocalDateTime at, DateTimeFormatter form) {
        return at.format(form) + " (or " + at.plusMinutes(1).format(MINUTE) + ")";
    }
}
