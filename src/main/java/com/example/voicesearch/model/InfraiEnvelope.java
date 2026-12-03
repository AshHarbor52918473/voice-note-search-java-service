package com.example.voicesearch.model;

import com.fasterxml.jackson.databind.JsonNode;

public record InfraiEnvelope(boolean ok, JsonNode data, InfraiError error, JsonNode metadata) {
}
