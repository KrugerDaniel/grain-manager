package br.com.grainmanager.registry.truck.out;

import br.com.grainmanager.registry.branch.out.BranchResponse;
import br.com.grainmanager.registry.truck.TruckEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record TruckResponse(
        UUID id,
        String licensePlate,
        BigDecimal tareKg,
        BranchResponse branch,
        boolean active
) {
    public static TruckResponse from(TruckEntity e) {
        return new TruckResponse(e.getId(), e.getLicensePlate(), e.getTareKg(), BranchResponse.from(e.getBranch()), e.isActive());
    }
}

