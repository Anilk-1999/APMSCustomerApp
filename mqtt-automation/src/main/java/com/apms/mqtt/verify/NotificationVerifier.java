package com.apms.mqtt.verify;

import com.apms.mqtt.api.NotificationApi;
import com.apms.mqtt.api.NotificationApi.Notification;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Reads the notifications API for the notifications that arrived after a noted id. Other machines of the organization
 * share the list, so a notification counts for a machine only when its message names it. The event name is matched with
 * surrounding spaces ignored ("Machine Bypass " arrives with a trailing space); a step checks the exact name.
 */
public class NotificationVerifier {

    private final NotificationApi notifications;
    private final Duration pollInterval;

    public NotificationVerifier(NotificationApi notifications, Duration pollInterval) {
        this.notifications = notifications;
        this.pollInterval = pollInterval;
    }

    /**
     * Scenarios in a row whose wait saw NO notification at all for the machine. TestPilot run of 2026-11-03 13:02: the
     * pipeline delivered nothing and all 26 scenarios sat out their 60 s each - 33 minutes to learn one fact.
     */
    private static final AtomicInteger SILENT_IN_A_ROW = new AtomicInteger();
    private static final int SILENT_LIMIT = 2;

    /** Reads until a notification of the event for the machine has arrived, for at most {@code within}. */
    public Result awaitFirst(String eventName, String machineName, long afterId, String bearerToken, Duration within) {
        if (SILENT_IN_A_ROW.get() >= SILENT_LIMIT) {
            throw new IllegalStateException("Not waiting for \"" + eventName + "\": the last " + SILENT_IN_A_ROW.get()
                    + " scenarios received no notification at all for " + machineName + " - the notification pipeline is"
                    + " not delivering (MD processor / consumer down?). Failing the rest of the run fast.");
        }
        AtomicReference<List<Notification>> arrived = new AtomicReference<>(List.of());
        try {
            Awaitility.await().pollDelay(Duration.ZERO).pollInterval(pollInterval).atMost(within)
                    .until(() -> !matching(read(afterId, bearerToken, arrived), eventName, machineName).isEmpty());
        } catch (ConditionTimeoutException none) {
            // the result is empty: the step's assertion says so with what did arrive
        }
        boolean silent = arrived.get().stream().noneMatch(n -> n.isFor(machineName));
        if (silent) SILENT_IN_A_ROW.incrementAndGet(); else SILENT_IN_A_ROW.set(0);
        return new Result(matching(arrived.get(), eventName, machineName), arrived.get(), machineName);
    }

    /** Keeps reading for {@code during}, so that a second notification of the event for the machine is seen. */
    public Result awaitNoSecond(String eventName, String machineName, long afterId, String bearerToken, Duration during) {
        AtomicReference<List<Notification>> arrived = new AtomicReference<>(List.of());
        try {
            Awaitility.await().pollDelay(Duration.ZERO).pollInterval(pollInterval).during(during).atMost(during.plusSeconds(30))
                    .until(() -> matching(read(afterId, bearerToken, arrived), eventName, machineName).size() <= 1);
        } catch (ConditionTimeoutException second) {
            // a second one arrived: the step's assertion counts them
        }
        return new Result(matching(arrived.get(), eventName, machineName), arrived.get(), machineName);
    }

    /** Everything that arrived after the noted id once {@code after} has passed: the discovery tool's list. */
    public List<Notification> collect(long afterId, String bearerToken, Duration after) {
        AtomicReference<List<Notification>> arrived = new AtomicReference<>(List.of());
        Awaitility.await().pollDelay(after).atMost(after.plusSeconds(30)).until(() -> read(afterId, bearerToken, arrived) != null);
        return arrived.get();
    }

    /**
     * Waits until no notification has arrived for {@code quiet}, so the ones a state change caused are not mistaken for
     * the ones the next publish causes. Fails when the list never stays quiet within {@code atMost}.
     */
    public void awaitQuiet(String bearerToken, Duration quiet, Duration atMost) {
        AtomicLong lastId = new AtomicLong(notifications.newestId(bearerToken));
        AtomicLong lastChange = new AtomicLong(System.currentTimeMillis());
        Awaitility.await().pollDelay(Duration.ZERO).pollInterval(pollInterval).atMost(atMost).until(() -> {
            long now = notifications.newestId(bearerToken);
            if (now != lastId.get()) {
                lastId.set(now);
                lastChange.set(System.currentTimeMillis());
            }
            return System.currentTimeMillis() - lastChange.get() >= quiet.toMillis();
        });
    }

    private List<Notification> read(long afterId, String bearerToken, AtomicReference<List<Notification>> arrived) {
        List<Notification> newer = notifications.newerThan(afterId, bearerToken);
        arrived.set(newer);
        return newer;
    }

    private static List<Notification> matching(List<Notification> list, String eventName, String machineName) {
        return list.stream().filter(n -> n.eventName().trim().equals(eventName) && n.isFor(machineName)).toList();
    }

    /**
     * {@code matched}: the event's notifications for the machine, newest first; {@code arrived}: every notification after
     * the noted one.
     */
    public record Result(List<Notification> matched, List<Notification> arrived, String machineName) {

        /** The event's first notification for the machine: the one the next checks read. */
        public Notification first() {
            return matched.get(matched.size() - 1);
        }

        /** Every notification that arrived, one per line, those of other machines marked: for a failure message. */
        public String arrivals() {
            if (arrived.isEmpty()) {
                return "  (none: the notifications API listed nothing newer than the noted notification)";
            }
            StringBuilder out = new StringBuilder();
            for (Notification n : arrived) {
                out.append("\n  ").append(n).append(n.isFor(machineName) ? "" : "   <- another machine");
            }
            return out.substring(1);
        }
    }
}
