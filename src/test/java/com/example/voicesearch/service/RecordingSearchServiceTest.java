package com.example.voicesearch.service;

import com.example.voicesearch.client.InfraiSearchClient;
import com.example.voicesearch.client.InfraiTextEmbeddingClient;
import com.example.voicesearch.model.AssetStatus;
import com.example.voicesearch.model.IngestedAsset;
import com.example.voicesearch.model.SearchHit;
import com.example.voicesearch.model.SearchRequest;
import com.example.voicesearch.model.SearchResponse;
import com.example.voicesearch.repo.InMemoryMediaAssetRepository;
import com.example.voicesearch.repo.MediaAssetRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RecordingSearchServiceTest {
    @Test
    void returnsOnlyReadyAssetsForTheRequestedCreator() {
        MediaAssetRepository repository = new InMemoryMediaAssetRepository();
        repository.save(new IngestedAsset(
                "asset-001",
                "creator-9",
                "April limit increase call",
                "call-recording",
                "call-001.wav",
                "customer asked to raise the transfer limit tomorrow",
                "2026-04-15T10:30:00Z",
                AssetStatus.READY,
                Instant.parse("2026-04-15T10:35:00Z")
        ));
        repository.save(new IngestedAsset(
                "asset-002",
                "creator-88",
                "Other creator call",
                "call-recording",
                "call-002.wav",
                "other transcript",
                "2026-04-15T11:00:00Z",
                AssetStatus.READY,
                Instant.parse("2026-04-15T11:05:00Z")
        ));
        repository.save(new IngestedAsset(
                "asset-003",
                "creator-9",
                "Still processing note",
                "voice-note",
                "note-003.m4a",
                "processing transcript",
                "2026-04-15T11:10:00Z",
                AssetStatus.PROCESSING,
                null
        ));

        RecordingSearchService service = new RecordingSearchService(
                repository,
                new StubEmbeddingClient(),
                new StubSearchClient()
        );

        SearchResponse response = service.search(
                new SearchRequest("creator-9", "customer asked to raise the transfer limit tomorrow", 5),
                "creator_recordings"
        );

        Assertions.assertEquals(1, response.hits().size());
        Assertions.assertEquals("asset-001", response.hits().get(0).assetId());
        Assertions.assertEquals("April limit increase call", response.hits().get(0).title());
    }

    static final class StubEmbeddingClient extends InfraiTextEmbeddingClient {
        StubEmbeddingClient() {
            super(new com.example.voicesearch.config.InfraiProperties("test-key", "https://api.infrai.cc/v1", "creator_recordings", "auto"));
        }

        @Override
        public List<Double> embed(String text) {
            return List.of(0.1, 0.2, 0.3);
        }
    }

    static final class StubSearchClient extends InfraiSearchClient {
        StubSearchClient() {
            super(null);
        }

        @Override
        public List<SearchHit> query(String collection, List<Double> embedding, int topK, Map<String, Object> filter) {
            return List.of(
                    new SearchHit("asset-001", 0.99, "asset-001", "creator-9", "April limit increase call", "2026-04-15T10:30:00Z", "customer asked to raise the transfer limit tomorrow"),
                    new SearchHit("asset-002", 0.91, "asset-002", "creator-88", "Other creator call", "2026-04-15T11:00:00Z", "other transcript"),
                    new SearchHit("asset-003", 0.89, "asset-003", "creator-9", "Still processing note", "2026-04-15T11:10:00Z", "processing transcript")
            );
        }
    }
}
