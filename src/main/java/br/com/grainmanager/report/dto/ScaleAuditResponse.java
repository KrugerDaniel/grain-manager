package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.util.List;

public record ScaleAuditResponse(
        String scaleId,
        String branchName,
        Summary summary,
        List<ScaleAuditSessionItem> sessions
) {
    public record Summary(
            long totalWeighings,
            BigDecimal totalNetWeightTon,
            BigDecimal averageNetWeightTonPerWeighing
    ) {}
}
