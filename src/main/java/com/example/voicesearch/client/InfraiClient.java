package com.example.voicesearch.client;

import com.example.voicesearch.config.InfraiProperties;
import com.example.voicesearch.model.InfraiEnvelope;
import com.example.voicesearch.model.InfraiError;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiClient {
    private final HttpClient httpClient;
    private final InfraiProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public InfraiClient(HttpClient httpClient, InfraiProperties properties) {
        this.httpClient = httpClient;
        this.properties = properties;
    }

    public JsonNode post(String path, Object body) {
        return post(path, body, 0);
    }

    private JsonNode post(String path, Object body, int attempt) {
        try {
            String json = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.apiBaseUrl() + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            InfraiEnvelope envelope = parseEnvelope(response.body());
            if (!envelope.ok()) {
                if (response.statusCode() == 429 && attempt < 3) {
                    long delayMs = retryDelayMillis(response, attempt);
                    sleep(delayMs);
                    return post(path, body, attempt + 1);
                }
                throw new InfraiException(envelope.error(), response.statusCode());
            }
            if (response.statusCode() >= 500) {
                throw new IllegalStateException("Unexpected upstream status: " + response.statusCode());
            }
            return envelope.data();
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize request", e);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("HTTP call failed", e);
        }
    }

    private InfraiEnvelope parseEnvelope(String body) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(body);
        boolean ok = root.path("ok").asBoolean(false);
        JsonNode data = root.path("data");
        JsonNode metadata = root.path("metadata");
        InfraiError error = null;
        if (root.hasNonNull("error") && !root.get("error").isMissingNode()) {
            JsonNode errorNode = root.get("error");
            error = new InfraiError(
                    errorNode.path("code").asText("UNKNOWN"),
                    errorNode.path("message").asText("Request failed")
            );
        }
        return new InfraiEnvelope(ok, data, error, metadata);
    }

    private long retryDelayMillis(HttpResponse<String> response, int attempt) {
        return response.headers()
                .firstValue("Retry-After")
                .map(value -> Long.parseLong(value) * 1000L)
                .orElse((long) Math.pow(2, attempt) * 500L);
    }

    private void sleep(long millis) throws InterruptedException {
        Thread.sleep(millis);
    }
}
