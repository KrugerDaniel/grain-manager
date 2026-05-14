package br.com.grainmanager.registry.grain.out;

import br.com.grainmanager.registry.grain.GrainEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record GrainResponse(
        UUID id,
        String name,
        BigDecimal purchasePricePerTon,
        BigDecimal stockKg,
        BigDecimal stockMaxKg
) {
    public static GrainResponse from(GrainEntity e) {
        return new GrainResponse(e.getId(), e.getName(), e.getPurchasePrice(), e.getStockKg(), e.getStockMaxKg());
    }
}

