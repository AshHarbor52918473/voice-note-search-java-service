package com.example.voicesearch.client;

import com.example.voicesearch.model.SearchHit;
import com.example.voicesearch.model.VectorDocument;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InfraiSearchClient {
    private final InfraiClient infrai;

    public InfraiSearchClient(InfraiClient infrai) {
        this.infrai = infrai;
    }

    public void upsert(String collection, VectorDocument document) {
        Map<String, Object> vector = new LinkedHashMap<>();
        vector.put("id", document.id());
        vector.put("embedding", document.embedding());
        vector.put("metadata", document.metadata());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("collection", collection);
        body.put("vectors", List.of(vector));
        infrai.post("/vector/upsert", body);
    }

    public List<SearchHit> query(String collection, List<Double> embedding, int topK, Map<String, Object> filter) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("collection", collection);
        body.put("embedding", embedding);
        body.put("top_k", topK);
        body.put("filter", filter);
        body.put("include_metadata", true);

        JsonNode data = infrai.post("/vector/query", body);
        List<SearchHit> hits = new ArrayList<>();
        for (JsonNode item : data.path("items")) {
            JsonNode metadata = item.path("metadata");
            hits.add(new SearchHit(
                    item.path("id").asText(),
                    item.path("score").asDouble(),
                    metadata.path("assetId").asText(),
                    metadata.path("creatorId").asText(),
                    metadata.path("title").asText(),
                    metadata.path("recordedAt").asText(),
                    metadata.path("transcript").asText()
            ));
        }
        return hits;
    }
}
