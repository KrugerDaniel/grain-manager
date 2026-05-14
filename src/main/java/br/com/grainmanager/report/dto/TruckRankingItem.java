package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TruckRankingItem(
        int position,
        UUID truckId,
        String licensePlate,
        String branchName,
        BigDecimal totalNetWeightTon,
        long tripsCount,
        BigDecimal averageNetWeightTonPerTrip,
        BigDecimal totalRevenueBrl
) {}
