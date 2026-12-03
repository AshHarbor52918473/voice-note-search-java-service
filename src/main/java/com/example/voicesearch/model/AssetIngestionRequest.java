package com.example.voicesearch.model;

public record AssetIngestionRequest(
        String assetId,
        String creatorId,
        String title,
        String assetType,
        String sourceName,
        String transcript,
        String recordedAt
) {
}
