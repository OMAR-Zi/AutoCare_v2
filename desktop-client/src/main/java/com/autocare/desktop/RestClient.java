package com.autocare.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class RestClient {
    private final String baseUrl;
    private final ObjectMapper mapper = new ObjectMapper();

    public RestClient() {
        this.baseUrl = System.getProperty("rest.url", "http://localhost:8080/api");
    }

    public JsonNode get(String path) throws Exception {
        HttpURLConnection connection = openConnection(path);
        connection.setRequestMethod("GET");
        return execute(connection);
    }

    public JsonNode post(String path, String json) throws Exception {
        return sendWithBody("POST", path, json);
    }

    public JsonNode put(String path, String json) throws Exception {
        return sendWithBody("PUT", path, json);
    }

    public void delete(String path) throws Exception {
        HttpURLConnection connection = openConnection(path);
        connection.setRequestMethod("DELETE");
        execute(connection);
    }

    private JsonNode sendWithBody(String method, String path, String json) throws Exception {
        HttpURLConnection connection = openConnection(path);
        connection.setRequestMethod(method);
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setDoOutput(true);

        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        connection.setFixedLengthStreamingMode(body.length);
        try (var output = connection.getOutputStream()) {
            output.write(body);
        }
        return execute(connection);
    }

    private HttpURLConnection openConnection(String path) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)
            URI.create(baseUrl + path).toURL().openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(10000);
        return connection;
    }

    private JsonNode execute(HttpURLConnection connection) throws Exception {
        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String body = stream == null ? "" : new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            if (status >= 400) {
                throw new IllegalArgumentException(apiMessage(body, status));
            }
            return body.isBlank() ? mapper.nullNode() : mapper.readTree(body);
        } finally {
            connection.disconnect();
        }
    }

    private String apiMessage(String body, int status) {
        try {
            JsonNode root = mapper.readTree(body);
            if (root.has("message")) return root.path("message").asText();
            if (root.has("error")) return root.path("error").asText();
        } catch (Exception ignored) {}
        return "REST request failed (HTTP " + status + ")";
    }
}
