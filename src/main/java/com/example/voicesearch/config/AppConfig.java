package com.example.voicesearch.config;

import com.example.voicesearch.client.InfraiClient;
import com.example.voicesearch.client.InfraiSearchClient;
import com.example.voicesearch.client.InfraiTextEmbeddingClient;
import com.example.voicesearch.repo.InMemoryMediaAssetRepository;
import com.example.voicesearch.repo.MediaAssetRepository;
import com.example.voicesearch.service.AssetIngestionService;
import com.example.voicesearch.service.CreatorDeliveryFacade;
import com.example.voicesearch.service.RecordingSearchService;
import java.net.http.HttpClient;
import java.time.Clock;

public final class AppConfig {
    private final InfraiProperties infraiProperties;
    private final HttpClient httpClient;
    private final MediaAssetRepository mediaAssetRepository = new InMemoryMediaAssetRepository();

    public AppConfig() {
        this.infraiProperties = InfraiProperties.fromEnvironment();
        this.httpClient = HttpClient.newHttpClient();
    }

    public InfraiProperties infraiProperties() {
        return infraiProperties;
    }

    public InfraiClient infraiClient() {
        return new InfraiClient(httpClient, infraiProperties);
    }

    public InfraiTextEmbeddingClient embeddingClient() {
        return new InfraiTextEmbeddingClient(infraiProperties);
    }

    public InfraiSearchClient searchClient() {
        return new InfraiSearchClient(infraiClient());
    }

    public MediaAssetRepository mediaAssetRepository() {
        return mediaAssetRepository;
    }

    public AssetIngestionService assetIngestionService() {
        return new AssetIngestionService(mediaAssetRepository(), embeddingClient(), searchClient(), Clock.systemUTC());
    }

    public RecordingSearchService recordingSearchService() {
        return new RecordingSearchService(mediaAssetRepository(), embeddingClient(), searchClient());
    }

    public CreatorDeliveryFacade creatorDeliveryFacade() {
        return new CreatorDeliveryFacade(assetIngestionService(), recordingSearchService());
    }
}
