package com.example.voicesearch.repo;

import com.example.voicesearch.model.IngestedAsset;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryMediaAssetRepository implements MediaAssetRepository {
    private final Map<String, IngestedAsset> assets = new LinkedHashMap<>();

    @Override
    public void save(IngestedAsset asset) {
        assets.put(asset.assetId(), asset);
    }

    @Override
    public Optional<IngestedAsset> findById(String assetId) {
        return Optional.ofNullable(assets.get(assetId));
    }

    @Override
    public Collection<IngestedAsset> findAll() {
        return assets.values();
    }
}
