package com.example;

import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.*;

public class OllamaService {

    private final HttpClient client;
    private final ObjectMapper mapper;

    private final String model;

    private final List<ChatMessage> history =
        new ArrayList<>();

    public OllamaService(String model) {
        this.model = model;

        this.client = HttpClient.newHttpClient();
        this.mapper = new ObjectMapper();
    }

    public String chat(String prompt) throws Exception {

        history.add(
            new ChatMessage("user", prompt)
        );

        Map<String, Object> body = new HashMap<>();

        body.put("model", model);
        body.put("stream", false);
        body.put("messages", history);

        String json = mapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(
                "http://localhost:11434/api/chat"
            ))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                "Erro Ollama: " + response.body()
            );
        }

        JsonNode root = mapper.readTree(response.body());

        String content = root
            .path("message")
            .path("content")
            .asText();

        history.add(
            new ChatMessage("assistant", content)
        );

        return content;
    }

    public void chatStream(
    String prompt,
    Consumer<String> onToken
) throws Exception {

    history.add(new ChatMessage("user", prompt));

    Map<String, Object> body = new HashMap<>();

    body.put("model", model);
    body.put("stream", true);
    body.put("messages", history);

    String json = mapper.writeValueAsString(body);

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create("http://localhost:11434/api/chat"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(json))
        .build();

    HttpResponse<Stream<String>> response = client.send(
        request,
        HttpResponse.BodyHandlers.ofLines()
    );

    if (response.statusCode() != 200) {
        response.body().close();
        throw new RuntimeException(
            "Erro Ollama: HTTP " + response.statusCode()
        );
    }

    StringBuilder fullResponse = new StringBuilder();

    try (Stream<String> lines = response.body()) {

        lines.forEach(line -> {
            try {
                JsonNode root = mapper.readTree(line);

                String content = root
                    .path("message")
                    .path("content")
                    .asText("");

                if (!content.isEmpty()) {
                    fullResponse.append(content);
                    onToken.accept(content);
                }

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    history.add(
        new ChatMessage("assistant", fullResponse.toString())
    );
}

    public void clearHistory() {
        history.clear();
    }
}