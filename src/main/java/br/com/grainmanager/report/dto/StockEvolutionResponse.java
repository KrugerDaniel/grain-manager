package br.com.grainmanager.report.dto;

import java.util.List;
import java.util.UUID;

public record StockEvolutionResponse(
        UUID grainId,
        String grainName,
        List<StockEvolutionItem> evolution
) {}
