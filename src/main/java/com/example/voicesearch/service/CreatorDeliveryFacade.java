package com.example.voicesearch.service;

import com.example.voicesearch.config.InfraiProperties;
import com.example.voicesearch.model.AssetIngestionRequest;
import com.example.voicesearch.model.IngestedAsset;
import com.example.voicesearch.model.SearchRequest;
import com.example.voicesearch.model.SearchResponse;

public final class CreatorDeliveryFacade {
    private final AssetIngestionService ingestionService;
    private final RecordingSearchService searchService;
    private final String collectionName;

    public CreatorDeliveryFacade(AssetIngestionService ingestionService, RecordingSearchService searchService) {
        this.ingestionService = ingestionService;
        this.searchService = searchService;
        this.collectionName = System.getenv().getOrDefault("INFRAI_COLLECTION", "creator_recordings");
    }

    public IngestedAsset ingest(AssetIngestionRequest request) {
        return ingestionService.ingest(request, collectionName);
    }

    public SearchResponse search(SearchRequest request) {
        return searchService.search(request, collectionName);
    }
}
