package com.apms.mqtt.payload;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * A full payload as the device sends it: payloads/{status}/{event}.json, e.g. waiting/waiting_scrap. The backend reads a
 * fixed schema, so the keys stay as captured. Values filled in when it is published: "NEW_UID" (an id the device makes
 * new for every capture: scrap, raw material, approval) gets a fresh one, the token placeholder gets the license token
 * from the settings, terminalTime gets the current time, and every other date-time (shift start and end, team login and
 * logout times, approval evidence due time) is moved to today - see {@link #withCapturedTimesMovedToNow()}.
 */
public final class MachinePayload {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    /** In a payload file: "a new id for this capture". */
    static final String NEW_UID = "NEW_UID";
    /** In a payload file: the license token, which never lives in a file. */
    static final String TOKEN_PLACEHOLDER = "<license.token, set at publish>";
    private static final DateTimeFormatter TERMINAL_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
    private static final DateTimeFormatter SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final java.util.regex.Pattern DATE_TIME =
            java.util.regex.Pattern.compile("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}(\\.(\\d{1,9}))?");
    /** The end of the Linux HMI capture session the templates come from (stage, 2026-11-03). */
    static final LocalDateTime CAPTURED_UNTIL = LocalDateTime.of(2026, 11, 3, 13, 27, 44);
    /** One offset for the whole run, so a login has the same time in every payload the run publishes. */
    private static final java.time.Duration CAPTURE_TO_NOW = java.time.Duration.between(CAPTURED_UNTIL, LocalDateTime.now());

    private final String template;
    private final ObjectNode json;

    private MachinePayload(String template, ObjectNode json) {
        this.template = template;
        this.json = json;
    }

    /** payloads/{template}.json, with a fresh id wherever it says NEW_UID. */
    public static MachinePayload fromTemplate(String template) {
        ObjectNode json = read(template);
        newUids(json);
        return new MachinePayload(template, json);
    }

    /** Every "NEW_UID" value, at any depth, becomes a new 16-hex-digit id: the form the device uses for one capture. */
    private static void newUids(JsonNode node) {
        if (node instanceof ObjectNode object) {
            object.fieldNames().forEachRemaining(name -> {
                JsonNode value = object.get(name);
                if (value.isTextual() && NEW_UID.equals(value.asText())) {
                    object.put(name, java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16));
                } else {
                    newUids(value);
                }
            });
        } else if (node.isArray()) {
            node.forEach(MachinePayload::newUids);
        }
    }

    public MachinePayload set(String dottedField, JsonNode value) {
        String[] path = dottedField.split("\\.");
        ObjectNode parent = json;
        for (int i = 0; i < path.length - 1; i++) {
            JsonNode child = parent.get(path[i]);
            if (child == null || !child.isObject()) {
                throw new IllegalStateException("Payload " + template + " has no object '" + path[i] + "' for '" + dottedField + "'");
            }
            parent = (ObjectNode) child;
        }
        String field = path[path.length - 1];
        if (!parent.has(field)) throw new IllegalStateException("Payload " + template + " has no '" + dottedField + "' field to set");
        parent.set(field, value);
        return this;
    }

    private static ObjectNode read(String path) {
        String resource = "payloads/" + path + ".json";
        try (InputStream in = MachinePayload.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new IllegalArgumentException("No payload " + resource + " on the classpath");
            JsonNode node = MAPPER.readTree(in);
            if (!node.isObject()) throw new IllegalArgumentException(resource + " is not a JSON object");
            return (ObjectNode) node;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + resource, e);
        }
    }

    public MachinePayload withLicenseToken(String token) {
        return set("token", com.fasterxml.jackson.databind.node.TextNode.valueOf(token));
    }

    public MachinePayload withTerminalTimeNow() {
        return set("terminalTime", com.fasterxml.jackson.databind.node.TextNode.valueOf(LocalDateTime.now().format(TERMINAL_TIME)));
    }

    /**
     * Moves every captured date-time by the time since the capture session ended, so the payload describes today: the
     * shift started as long ago as it had then and ends as much later, logins come before their logouts, and the
     * evidence due time keeps its distance. Each value keeps its own form ("11:19:58.867", "11:31:00.000000").
     */
    public MachinePayload withCapturedTimesMovedToNow() {
        moveDateTimes(json);
        return this;
    }

    private static void moveDateTimes(JsonNode node) {
        if (node instanceof ObjectNode object) {
            object.fieldNames().forEachRemaining(name -> {
                JsonNode value = object.get(name);
                if (value.isTextual() && DATE_TIME.matcher(value.asText()).matches()) {
                    object.put(name, moved(value.asText()));
                } else {
                    moveDateTimes(value);
                }
            });
        } else if (node.isArray()) {
            node.forEach(MachinePayload::moveDateTimes);
        }
    }

    private static String moved(String captured) {
        java.util.regex.Matcher m = DATE_TIME.matcher(captured);
        if (!m.matches()) throw new IllegalArgumentException("Not a payload date-time: " + captured);
        LocalDateTime at = LocalDateTime.parse(captured.replace(' ', 'T')).plus(CAPTURE_TO_NOW);
        String fraction = m.group(2);
        if (fraction == null) return at.format(SECONDS);
        String nanos = String.format("%09d", at.getNano());
        return at.format(SECONDS) + "." + nanos.substring(0, fraction.length());
    }

    public String template() {
        return template;
    }

    public String toJson() {
        if (TOKEN_PLACEHOLDER.equals(json.path("token").asText())) {
            throw new IllegalStateException("Payload " + template + " still has the token placeholder: call withLicenseToken first");
        }
        try {
            return MAPPER.writeValueAsString(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot write payload " + template, e);
        }
    }
}
