package com.example.voicesearch.model;

import java.util.List;

public record SearchResponse(String creatorId, List<SearchHit> hits) {
}
