package br.com.grainmanager.registry.scale.out;

import br.com.grainmanager.registry.branch.out.BranchResponse;
import br.com.grainmanager.registry.scale.ScaleEntity;

public record ScaleCreatedResponse(
        String id,
        BranchResponse branch,
        String apiKey,
        boolean active
) {
    public static ScaleCreatedResponse from(ScaleEntity e, String rawApiKey) {
        return new ScaleCreatedResponse(e.getId(), BranchResponse.from(e.getBranch()), rawApiKey, e.isActive());
    }
}
