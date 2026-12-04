package com.autocare.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RestClient {
    private final String baseUrl;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public RestClient() {
        this.baseUrl = System.getProperty("rest.url", "http://localhost:8080/api");
    }

    public JsonNode get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IllegalArgumentException(apiMessage(response.body(), response.statusCode()));
        }
        return response.body().isBlank() ? mapper.nullNode() : mapper.readTree(response.body());
    }

    public JsonNode post(String path, String json) throws Exception {
        return sendWithBody("POST", path, json);
    }

    public JsonNode put(String path, String json) throws Exception {
        return sendWithBody("PUT", path, json);
    }

    public void delete(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).DELETE().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IllegalArgumentException(apiMessage(response.body(), response.statusCode()));
        }
    }

    private JsonNode sendWithBody(String method, String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
            .header("Content-Type", "application/json")
            .method(method, HttpRequest.BodyPublishers.ofString(json))
            .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IllegalArgumentException(apiMessage(response.body(), response.statusCode()));
        }
        return response.body().isBlank() ? mapper.nullNode() : mapper.readTree(response.body());
    }

    private String apiMessage(String body, int status) {
        try {
            JsonNode root = mapper.readTree(body);
            if (root.has("message")) return root.path("message").asText();
        } catch (Exception ignored) {}
        return "REST request failed (HTTP " + status + ")";
    }
}
