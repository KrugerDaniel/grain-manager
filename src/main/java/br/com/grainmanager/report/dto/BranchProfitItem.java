package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BranchProfitItem(
        UUID branchId,
        String branchName,
        String branchState,
        BigDecimal totalCost,
        BigDecimal totalRevenue,
        BigDecimal grossProfit,
        BigDecimal averageMarginPct,
        long weighingsCount,
        BigDecimal totalNetWeightTon
) {}
