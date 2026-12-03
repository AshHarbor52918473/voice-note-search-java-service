package com.example.voicesearch.model;

public record SearchRequest(String creatorId, String query, int topK) {
}
