package com.apms.mqtt.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

/** One HTTP client for every API: JSON in and out, a failure carries the method, URL, status and body. */
public class HttpApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(HttpApiClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public static String bearer(String token) {
        return "Bearer " + token;
    }

    public static String basic(String user, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    public JsonNode getJson(String url, Map<String, String> headers) {
        return readJson("GET", url, send(request(url, headers).GET().build(), HttpResponse.BodyHandlers.ofString()));
    }

    public JsonNode postJson(String url, Object body, Map<String, String> headers) {
        HttpRequest request = request(url, headers)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(write(body)))
                .build();
        return readJson("POST", url, send(request, HttpResponse.BodyHandlers.ofString()));
    }

    public byte[] getBytes(String url, Map<String, String> headers) {
        HttpResponse<byte[]> response = send(request(url, headers).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new ApiException("GET", url, response.statusCode(), new String(response.body(), StandardCharsets.UTF_8));
        }
        return response.body();
    }

    private HttpRequest.Builder request(String url, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).header("accept", "application/json");
        headers.forEach(builder::header);
        return builder;
    }

    private <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
        long started = System.currentTimeMillis();
        try {
            HttpResponse<T> response = http.send(request, handler);
            LOG.debug("{} {} -> {} in {} ms", request.method(), request.uri(), response.statusCode(), System.currentTimeMillis() - started);
            return response;
        } catch (IOException e) {
            throw new ApiException(request.method(), request.uri().toString(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(request.method(), request.uri().toString(), e);
        }
    }

    private JsonNode readJson(String method, String url, HttpResponse<String> response) {
        if (response.statusCode() != 200) throw new ApiException(method, url, response.statusCode(), response.body());
        try {
            return MAPPER.readTree(response.body());
        } catch (JsonProcessingException e) {
            throw new ApiException(method, url, e);
        }
    }

    private static String write(Object body) {
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot write request body as JSON: " + body, e);
        }
    }
}
