package com.example.voicesearch.model;

public record SearchHit(
        String id,
        double score,
        String assetId,
        String creatorId,
        String title,
        String recordedAt,
        String transcript
) {
}
