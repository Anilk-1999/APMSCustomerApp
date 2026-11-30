package com.apms.mqtt.verify;

import com.apms.mqtt.api.SessionApi;
import com.apms.mqtt.payload.MachineStatus;
import com.fasterxml.jackson.databind.JsonNode;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Polls the sessions list until the live session shows the expected status, or the timeout passes. */
public class LiveSessionVerifier {

    private final SessionApi sessions;

    public LiveSessionVerifier(SessionApi sessions) {
        this.sessions = sessions;
    }

    public Result awaitStatus(MachineStatus expected, String machineId, String bearerToken, Duration timeout, Duration pollInterval) {
        AtomicReference<JsonNode> lastSeen = new AtomicReference<>();
        AtomicReference<JsonNode> matched = new AtomicReference<>();
        try {
            Awaitility.await()
                    .pollDelay(Duration.ZERO)
                    .pollInterval(pollInterval)
                    .atMost(timeout)
                    .until(() -> {
                        List<JsonNode> live = sessions.liveSessions(machineId, bearerToken);
                        for (JsonNode session : live) {
                            lastSeen.set(session);
                            if (session.has("status") && expected.matchesLive(session.get("status").asInt())) {
                                matched.set(session);
                                return true;
                            }
                        }
                        return false;
                    });
        } catch (ConditionTimeoutException timedOut) {
            // No live session at all usually means the backend is not processing anything: say since when.
            JsonNode newest = lastSeen.get() == null ? sessions.newestSession(machineId, NEWEST_LOOKBACK_DAYS, bearerToken) : null;
            return new Result(null, lastSeen.get(), newest);
        }
        return new Result(matched.get(), lastSeen.get(), null);
    }

    private static final int NEWEST_LOOKBACK_DAYS = 7;

    public record Result(JsonNode matched, JsonNode lastSeenLive, JsonNode newestSession) {

        public boolean found() {
            return matched != null;
        }

        public String describeMiss() {
            if (lastSeenLive != null) {
                return "the live session showed status " + lastSeenLive.path("status").asInt() + ". Full record: " + lastSeenLive;
            }
            String miss = "no live session (ses_id=0) was listed at all, yesterday or today";
            if (newestSession == null) {
                return miss + ", and the machine has no session in the last " + NEWEST_LOOKBACK_DAYS + " days: the backend"
                        + " has recorded nothing for it (is it the right machine.id, and is the stage service that consumes"
                        + " the MQTT data running?)";
            }
            return miss + ". The machine's newest session in the last " + NEWEST_LOOKBACK_DAYS + " days was created "
                    + newestSession.path("cdt").asText() + " (ses_id " + newestSession.path("ses_id").asInt() + ", "
                    + newestSession.path("start_time").asText() + " to " + newestSession.path("end_time").asText()
                    + "). If that is not from the last hours, the backend stopped recording sessions then, even the"
                    + " shift changeovers it makes by itself: the stage service that consumes the MQTT data needs the"
                    + " backend team, no test change can fix it.";
        }
    }
}
