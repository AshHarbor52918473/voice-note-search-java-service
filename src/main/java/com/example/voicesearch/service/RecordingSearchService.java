package com.example.voicesearch.service;

import com.example.voicesearch.client.InfraiSearchClient;
import com.example.voicesearch.client.InfraiTextEmbeddingClient;
import com.example.voicesearch.model.AssetStatus;
import com.example.voicesearch.model.SearchHit;
import com.example.voicesearch.model.SearchRequest;
import com.example.voicesearch.model.SearchResponse;
import com.example.voicesearch.repo.MediaAssetRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class RecordingSearchService {
    private final MediaAssetRepository repository;
    private final InfraiTextEmbeddingClient embeddingClient;
    private final InfraiSearchClient searchClient;

    public RecordingSearchService(MediaAssetRepository repository, InfraiTextEmbeddingClient embeddingClient, InfraiSearchClient searchClient) {
        this.repository = repository;
        this.embeddingClient = embeddingClient;
        this.searchClient = searchClient;
    }

    public SearchResponse search(SearchRequest request, String collectionName) {
        List<Double> queryEmbedding = embeddingClient.embed(request.query());
        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("creatorId", request.creatorId());

        Set<String> readyAssetIds = repository.findAll().stream()
                .filter(asset -> asset.creatorId().equals(request.creatorId()))
                .filter(asset -> asset.status() == AssetStatus.READY)
                .map(asset -> asset.assetId())
                .collect(Collectors.toSet());

        List<SearchHit> hits = searchClient.query(collectionName, queryEmbedding, request.topK(), filter).stream()
                .filter(hit -> readyAssetIds.contains(hit.assetId()))
                .toList();

        return new SearchResponse(request.creatorId(), hits);
    }
}
