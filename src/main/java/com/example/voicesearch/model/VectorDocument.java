package com.example.voicesearch.model;

import java.util.Map;
import java.util.List;

public record VectorDocument(String id, List<Double> embedding, Map<String, Object> metadata) {
}
