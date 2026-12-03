package com.example.voicesearch.repo;

import com.example.voicesearch.model.IngestedAsset;
import java.util.Collection;
import java.util.Optional;

public interface MediaAssetRepository {
    void save(IngestedAsset asset);
    Optional<IngestedAsset> findById(String assetId);
    Collection<IngestedAsset> findAll();
}
