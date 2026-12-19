package com.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OllamaManager {

    private static final String URL =
        "http://localhost:11434";

    private Process process;

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(2))
        .build();

    public boolean isRunning() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .timeout(Duration.ofSeconds(2))
                .GET()
                .build();

            HttpResponse<Void> response = client.send(
                request,
                HttpResponse.BodyHandlers.discarding()
            );

            return response.statusCode() == 200;

        } catch (Exception e) {
            return false;
        }
    }

    public void start() throws IOException, InterruptedException {

        if (isRunning()) {
            System.out.println("Ollama ja esta rodando!");
            return;
        }

        System.out.println("Iniciando Ollama...");

        process = new ProcessBuilder("ollama", "serve")
            .redirectErrorStream(true)
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .start();

        // Aguarda o servidor ficar disponível.
        for (int i = 0; i < 30; i++) {

            if (isRunning()) {
                System.out.println("Ollama iniciado com sucesso!");
                return;
            }

            if (!process.isAlive()) {
                throw new RuntimeException(
                    "O processo do Ollama foi encerrado."
                );
            }

            Thread.sleep(1000);
        }

        throw new RuntimeException(
            "O Ollama nao respondeu dentro do tempo esperado."
        );
    }

    public void stop() {
        if (process != null && process.isAlive()) {
            process.destroy();
        }
    }
}