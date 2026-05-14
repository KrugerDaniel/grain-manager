package br.com.grainmanager.registry.scale.out;

import br.com.grainmanager.registry.branch.out.BranchResponse;
import br.com.grainmanager.registry.scale.ScaleEntity;

public record ScaleResponse(
        String id,
        BranchResponse branch,
        boolean active
) {
    public static ScaleResponse from(ScaleEntity e) {
        return new ScaleResponse(e.getId(), BranchResponse.from(e.getBranch()), e.isActive());
    }
}
