package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockEvolutionItem(
        LocalDate date,
        BigDecimal addedKg,
        BigDecimal cumulativeStockKg,
        long weighingsCount
) {}
