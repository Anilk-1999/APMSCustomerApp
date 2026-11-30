package com.apms.mqtt.api;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.http.HttpApiClient;
import com.fasterxml.jackson.databind.JsonNode;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The dashboard's notifications (dashservice list-notifications/v2), newest first. Every response is checked the way
 * APMSRestAssured checks one: HTTP 200, msg "Notifications fetched", data.count equal to the list's size, and every
 * notification with its id, event name, message and time. A response in any other shape fails at once, so a broken or
 * empty answer can never read as "no notification arrived" or let an old notification count as new.
 */
public class NotificationApi {

    static final String FETCHED = "Notifications fetched";
    private static final int PAGE = 50;
    /** Pages read to reach the noted notification: 1000 newer ones would mean the check lost its place. */
    private static final int MAX_PAGES = 20;

    /** The machine is named only in the message: "the Test Apms was started ...", "Test Apms for 15*15 product ...". */
    public record Notification(long msgLogId, String eventName, String message, String sentAt) {

        public boolean isFor(String machineName) {
            return Pattern.compile("(?<![\\w])" + Pattern.quote(machineName) + "(?![\\w])").matcher(message).find();
        }

        @Override
        public String toString() {
            return "#" + msgLogId + " [" + eventName + "] " + message;
        }
    }

    private record Page(List<Notification> notifications, boolean hasMore, String nextCursor) {
    }

    private final HttpApiClient http;

    public NotificationApi(HttpApiClient http) {
        this.http = http;
    }

    /** Every notification newer than {@code afterId}, newest first, from as many pages as that takes. */
    public List<Notification> newerThan(long afterId, String bearerToken) {
        List<Notification> newer = new ArrayList<>();
        String cursor = null;
        for (int page = 0; page < MAX_PAGES; page++) {
            Page p = page(PAGE, cursor, bearerToken);
            for (Notification n : p.notifications()) {
                if (n.msgLogId() <= afterId) {
                    return newer;
                }
                newer.add(n);
            }
            if (!p.hasMore()) {
                return newer;
            }
            cursor = p.nextCursor();
        }
        throw new IllegalStateException("More than " + (MAX_PAGES * PAGE) + " notifications are newer than #" + afterId
                + ": the notifications API did not reach the one noted before the publish");
    }

    /** The newest notification's id: the new ones are those after it. An empty list fails: there is nothing to look past. */
    public long newestId(String bearerToken) {
        Page p = page(1, null, bearerToken);
        if (p.notifications().isEmpty()) {
            throw new IllegalStateException("The notifications API returned no notification at all, so there is no newest one "
                    + "to look past: check the login's organization and " + Environment.notificationsUrl());
        }
        return p.notifications().get(0).msgLogId();
    }

    private Page page(int limit, String cursor, String bearerToken) {
        String url = Environment.notificationsUrl() + "?limit=" + limit
                + (cursor == null ? "" : "&cursor=" + URLEncoder.encode(cursor, StandardCharsets.UTF_8));
        // the client fails on anything but HTTP 200
        JsonNode root = http.getJson(url, Map.of("Authorization", HttpApiClient.bearer(bearerToken)));
        String msg = root.path("msg").asText("");
        require(FETCHED.equals(msg), url, "msg is \"" + msg + "\", not \"" + FETCHED + "\"", root);
        JsonNode data = root.path("data");
        JsonNode list = data.path("data");
        require(list.isArray(), url, "data.data is not a list", root);
        require(data.path("count").asInt(-1) == list.size(), url,
                "data.count is " + data.path("count") + " but data.data holds " + list.size(), root);
        List<Notification> notifications = new ArrayList<>();
        for (JsonNode n : list) {
            Notification notification = new Notification(n.path("msg_log_id").asLong(0), n.path("event_name").asText(""),
                    n.path("message").asText(""), n.path("sent_at").asText(""));
            require(notification.msgLogId() > 0 && !notification.eventName().isBlank() && !notification.message().isBlank()
                    && !notification.sentAt().isBlank(), url, "a notification lacks its msg_log_id, event_name, message or sent_at: " + n, root);
            notifications.add(notification);
        }
        boolean hasMore = data.path("has_more").asBoolean(false);
        String nextCursor = data.path("next_cursor").asText("");
        require(!hasMore || !nextCursor.isEmpty(), url, "has_more is true but next_cursor is empty", root);
        return new Page(notifications, hasMore, nextCursor);
    }

    private static void require(boolean ok, String url, String problem, JsonNode root) {
        if (!ok) {
            String body = root.toString();
            throw new IllegalStateException("The notifications API (GET " + url + ") answered in an unexpected shape: " + problem
                    + ". Body: " + (body.length() > 600 ? body.substring(0, 600) + "…" : body));
        }
    }
}
