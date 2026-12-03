package com.example.voicesearch.service;

import com.example.voicesearch.client.InfraiSearchClient;
import com.example.voicesearch.client.InfraiTextEmbeddingClient;
import com.example.voicesearch.model.AssetIngestionRequest;
import com.example.voicesearch.model.AssetStatus;
import com.example.voicesearch.model.IngestedAsset;
import com.example.voicesearch.model.VectorDocument;
import com.example.voicesearch.repo.MediaAssetRepository;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AssetIngestionService {
    private final MediaAssetRepository repository;
    private final InfraiTextEmbeddingClient embeddingClient;
    private final InfraiSearchClient searchClient;
    private final Clock clock;

    public AssetIngestionService(MediaAssetRepository repository, InfraiTextEmbeddingClient embeddingClient, InfraiSearchClient searchClient, Clock clock) {
        this.repository = repository;
        this.embeddingClient = embeddingClient;
        this.searchClient = searchClient;
        this.clock = clock;
    }

    public IngestedAsset ingest(AssetIngestionRequest request, String collectionName) {
        IngestedAsset processing = new IngestedAsset(
                request.assetId(),
                request.creatorId(),
                request.title(),
                request.assetType(),
                request.sourceName(),
                request.transcript(),
                request.recordedAt(),
                AssetStatus.PROCESSING,
                null
        );
        repository.save(processing);

        List<Double> embedding = embeddingClient.embed(request.transcript());
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("assetId", request.assetId());
        metadata.put("creatorId", request.creatorId());
        metadata.put("title", request.title());
        metadata.put("recordedAt", request.recordedAt());
        metadata.put("transcript", request.transcript());
        metadata.put("assetType", request.assetType());

        searchClient.upsert(collectionName, new VectorDocument(request.assetId(), embedding, metadata));
        IngestedAsset ready = processing.markReady(clock.instant());
        repository.save(ready);
        return ready;
    }
}
