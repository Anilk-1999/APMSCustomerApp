package com.apms.mqtt.api;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.http.HttpApiClient;
import com.apms.mqtt.mqtt.MqttCredentials;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/** The processor service. Every call needs HTTP Basic Auth with the apms-device-user credentials. */
public class DeviceApi {

    private final HttpApiClient http;

    public DeviceApi(HttpApiClient http) {
        this.http = http;
    }

    public MqttCredentials reissueMqttToken(String deviceUuid) {
        JsonNode root = http.getJson(Environment.tokenReissueUrl() + deviceUuid, basicAuth());
        JsonNode server = root.path("mqtt_server");
        return new MqttCredentials(
                text(root, "username"),
                text(root, "password"),
                text(server, "host"),
                server.path("port").asInt(),
                text(root, "ca_cert_url"),
                text(root, "publish_to"),
                text(root, "subscribe_to"),
                root.path("keep_alive").asInt());
    }

    public byte[] downloadCaCert(String caCertUrl) {
        return http.getBytes(caCertUrl, basicAuth());
    }

    private static Map<String, String> basicAuth() {
        return Map.of("Authorization", HttpApiClient.basic(Environment.processorUsername(), Environment.processorPassword()));
    }

    private static String text(JsonNode node, String field) {
        String value = node.path(field).asText("");
        if (value.isEmpty()) throw new IllegalStateException("Token reissue response has no '" + field + "': " + node);
        return value;
    }
}
