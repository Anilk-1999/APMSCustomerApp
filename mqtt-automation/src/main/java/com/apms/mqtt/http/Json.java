package com.apms.mqtt.http;

import com.fasterxml.jackson.databind.JsonNode;

/** Reading values out of API responses. */
public final class Json {

    private Json() {
    }

    /** The field's value as text, or null when the field is missing or JSON null. */
    public static String textOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }
}
