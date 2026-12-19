package com.example;

public record ChatMessage(
    String role,
    String content
) {}