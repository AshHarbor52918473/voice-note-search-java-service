package com.example.voicesearch.client;

import com.example.voicesearch.config.InfraiProperties;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.embeddings.EmbeddingCreateParams;
import java.util.List;

public class InfraiTextEmbeddingClient {
    private final OpenAIClient client;
    private final InfraiProperties properties;

    public InfraiTextEmbeddingClient(InfraiProperties properties) {
        this.properties = properties;
        this.client = OpenAIOkHttpClient.builder()
                .apiKey(properties.apiKey())
                .baseUrl("https://api.infrai.cc/v1")
                .build();
    }

    public List<Double> embed(String text) {
        EmbeddingCreateParams params = EmbeddingCreateParams.builder()
                .model(properties.embeddingModel())
                .input(text)
                .build();

        return client.embeddings().create(params)
                .data()
                .get(0)
                .embedding()
                .stream()
                .map(Number::doubleValue)
                .toList();
    }
}
