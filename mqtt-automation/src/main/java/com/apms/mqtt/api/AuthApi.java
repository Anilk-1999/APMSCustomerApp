package com.apms.mqtt.api;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.http.HttpApiClient;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/** Dashboard login: the Bearer token for the verify APIs. It has nothing to do with the MQTT connection. */
public class AuthApi {

    private final HttpApiClient http;

    public AuthApi(HttpApiClient http) {
        this.http = http;
    }

    public String login(String email, String password) {
        JsonNode root = http.postJson(Environment.loginUrl(), Map.of("email", email, "password", password), Map.of());
        String token = root.path("data").path("access_token").asText("");
        if (token.isEmpty()) throw new IllegalStateException("Login for " + email + " returned no access_token: " + root);
        return token;
    }
}
