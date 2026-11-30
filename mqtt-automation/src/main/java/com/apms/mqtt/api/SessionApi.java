package com.apms.mqtt.api;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.http.HttpApiClient;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Machine sessions on the dashboard service. The live session (ses_id 0) in today's sessions list is the ground truth
 * for a published status; session-details answers only for some ses_status values, so it is used for field checks.
 */
public class SessionApi {

    private final HttpApiClient http;

    public SessionApi(HttpApiClient http) {
        this.http = http;
    }

    public JsonNode sessionsBetween(String machineId, LocalDate from, LocalDate to, String bearerToken) {
        String url = Environment.sessionsListUrl() + machineId + "?start_date=" + from + "&end_date=" + to;
        return http.getJson(url, auth(bearerToken)).path("data");
    }

    /**
     * The in-progress session (ses_id 0). The list files a session under the date its shift started, so after midnight
     * the night shift's live session is under yesterday: both days are read (stage, 2026-11-08: the 20:00-07:59 shift).
     */
    public List<JsonNode> liveSessions(String machineId, String bearerToken) {
        LocalDate today = LocalDate.now();
        List<JsonNode> live = new ArrayList<>();
        for (JsonNode session : sessionsBetween(machineId, today.minusDays(1), today, bearerToken)) {
            if (session.has("ses_id") && session.get("ses_id").asInt() == 0) live.add(session);
        }
        return live;
    }

    /** The session with the latest cdt in the last {@code days} days, or null when the machine has none at all. */
    public JsonNode newestSession(String machineId, int days, String bearerToken) {
        LocalDate today = LocalDate.now();
        JsonNode newest = null;
        for (JsonNode session : sessionsBetween(machineId, today.minusDays(days), today, bearerToken)) {
            String cdt = session.path("cdt").asText("");
            if (newest == null || cdt.compareTo(newest.path("cdt").asText("")) > 0) newest = session;
        }
        return newest;
    }

    public JsonNode sessionDetails(String machineId, int sesId, int sesStatus, String bearerToken) {
        String url = Environment.sessionDetailsUrl() + machineId + "/" + sesId + "?ses_status=" + sesStatus;
        return http.getJson(url, auth(bearerToken)).path("data");
    }

    private static Map<String, String> auth(String bearerToken) {
        return Map.of("Authorization", HttpApiClient.bearer(bearerToken));
    }
}
