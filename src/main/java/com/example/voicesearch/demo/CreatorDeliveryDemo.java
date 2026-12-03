package com.example.voicesearch.demo;

import com.example.voicesearch.config.AppConfig;
import com.example.voicesearch.model.AssetIngestionRequest;
import com.example.voicesearch.model.SearchRequest;
import com.example.voicesearch.model.SearchResponse;
import com.example.voicesearch.service.CreatorDeliveryFacade;

public final class CreatorDeliveryDemo {
    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        CreatorDeliveryFacade facade = config.creatorDeliveryFacade();

        AssetIngestionRequest asset = new AssetIngestionRequest(
                "asset-001",
                "creator-9",
                "April limit increase call",
                "call-recording",
                "call-001.wav",
                "Customer asked to raise the transfer limit tomorrow after payroll clears. Analyst confirmed manual review steps.",
                "2026-04-15T10:30:00Z"
        );

        facade.ingest(asset);

        SearchResponse response = facade.search(new SearchRequest(
                "creator-9",
                "raise the transfer limit tomorrow",
                3
        ));

        System.out.println("creator=" + response.creatorId());
        for (var hit : response.hits()) {
            System.out.println(hit.assetId() + " | " + hit.title() + " | score=" + hit.score());
        }
    }
}
