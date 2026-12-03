package com.example.voicesearch.model;

import java.time.Instant;

public record IngestedAsset(
        String assetId,
        String creatorId,
        String title,
        String assetType,
        String sourceName,
        String transcript,
        String recordedAt,
        AssetStatus status,
        Instant indexedAt
) {
    public IngestedAsset markReady(Instant now) {
        return new IngestedAsset(assetId, creatorId, title, assetType, sourceName, transcript, recordedAt, AssetStatus.READY, now);
    }
}
