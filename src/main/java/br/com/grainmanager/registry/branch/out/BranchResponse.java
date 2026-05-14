package br.com.grainmanager.registry.branch.out;

import br.com.grainmanager.registry.branch.BranchEntity;

import java.util.UUID;

public record BranchResponse(
        UUID id,
        String name,
        String city,
        String state
) {
    public static BranchResponse from(BranchEntity e) {
        return new BranchResponse(e.getId(), e.getName(), e.getCity(), e.getState());
    }
}

