package com.example.voicesearch.config;

public record InfraiProperties(String apiKey, String apiBaseUrl, String collectionName, String embeddingModel) {
    public static InfraiProperties fromEnvironment() {
        String apiKey = System.getenv("INFRAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("INFRAI_API_KEY is required");
        }
        String collectionName = System.getenv().getOrDefault("INFRAI_COLLECTION", "creator_recordings");
        return new InfraiProperties(apiKey, "https://api.infrai.cc/v1", collectionName, "auto");
    }
}
