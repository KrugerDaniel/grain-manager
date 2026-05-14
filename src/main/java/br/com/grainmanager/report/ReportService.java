package br.com.grainmanager.report;

import br.com.grainmanager.commons.exception.NotFoundException;
import br.com.grainmanager.registry.grain.GrainEntity;
import br.com.grainmanager.registry.grain.GrainRepository;
import br.com.grainmanager.registry.scale.ScaleEntity;
import br.com.grainmanager.registry.scale.ScaleService;
import br.com.grainmanager.report.dto.*;
import br.com.grainmanager.report.dto.AlertItem.AlertSeverity;
import br.com.grainmanager.report.dto.AlertItem.AlertType;
import br.com.grainmanager.report.dto.RealizedMarginResponse.GrainMarginItem;
import br.com.grainmanager.report.projection.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    ReportRepository reportRepository;
    GrainRepository grainRepository;
    ScaleService scaleService;

    public List<PeriodReportItem> getProfitByPeriod(LocalDate from, LocalDate to, GroupBy groupBy, UUID branchId) {
        return reportRepository.findProfitByPeriod(
                        groupBy.toDateTrunc(),
                        from.atStartOfDay(),
                        to.atTime(LocalTime.MAX),
                        branchId != null ? branchId.toString() : null)
                .stream()
                .map(p -> new PeriodReportItem(
                        p.getPeriod(),
                        p.getTotalCostBrl(),
                        p.getTotalRevenueBrl(),
                        p.getGrossProfitBrl(),
                        p.getAverageMarginPct(),
                        p.getWeighingsCount(),
                        p.getTotalNetWeightTon()))
                .toList();
    }

    public List<BranchProfitItem> getProfitByBranch(LocalDate from, LocalDate to) {
        return reportRepository.findProfitByBranch(from.atStartOfDay(), to.atTime(LocalTime.MAX))
                .stream()
                .map(p -> new BranchProfitItem(
                        UUID.fromString(p.getBranchId()),
                        p.getBranchName(),
                        p.getBranchState(),
                        p.getTotalCost(),
                        p.getTotalRevenue(),
                        p.getGrossProfit(),
                        p.getAverageMarginPct(),
                        p.getWeighingsCount(),
                        p.getTotalNetWeightTon()))
                .toList();
    }

    public List<GrainProfitItem> getProfitByGrain(LocalDate from, LocalDate to, UUID branchId) {
        return reportRepository.findProfitByGrain(
                        from.atStartOfDay(),
                        to.atTime(LocalTime.MAX),
                        branchId != null ? branchId.toString() : null)
                .stream()
                .map(p -> new GrainProfitItem(
                        UUID.fromString(p.getGrainTypeId()),
                        p.getGrainTypeName(),
                        p.getTotalCostBrl(),
                        p.getTotalRevenueBrl(),
                        p.getGrossProfitBrl(),
                        p.getAverageMarginPct(),
                        p.getCurrentStockKg(),
                        p.getWeighingsCount(),
                        p.getTotalNetWeightTon()))
                .toList();
    }

    public List<TruckRankingItem> getTruckRanking(LocalDate from, LocalDate to, UUID branchId, int limit) {
        final List<TruckRankingProjection> rows = reportRepository.findTruckRanking(
                from.atStartOfDay(),
                to.atTime(LocalTime.MAX),
                branchId != null ? branchId.toString() : null,
                limit);

        final AtomicInteger position = new AtomicInteger(1);
        return rows.stream()
                .map(p -> new TruckRankingItem(
                        position.getAndIncrement(),
                        UUID.fromString(p.getTruckId()),
                        p.getLicensePlate(),
                        p.getBranchName(),
                        p.getTotalNetWeightTon(),
                        p.getTripsCount(),
                        p.getAvgNetWeightTonPerTrip(),
                        p.getTotalRevenueBrl()))
                .toList();
    }

    public ScaleAuditResponse getScaleAudit(String scaleId, LocalDate from, LocalDate to) {
        final ScaleEntity scale = scaleService.findEntityById(scaleId);

        final List<ScaleAuditSessionItem> sessions = reportRepository
                .findScaleAuditSessions(scaleId, from.atStartOfDay(), to.atTime(LocalTime.MAX))
                .stream()
                .map(p -> new ScaleAuditSessionItem(
                        UUID.fromString(p.getId()),
                        p.getLicensePlate(),
                        p.getGrossWeightKg(),
                        p.getNetWeightKg(),
                        p.getGrainTypeName(),
                        p.getWeighedAt()))
                .toList();

        final BigDecimal totalNetWeightTon = sessions.stream()
                .map(ScaleAuditSessionItem::netWeightKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP);

        final BigDecimal avg = sessions.isEmpty() ? BigDecimal.ZERO : totalNetWeightTon.divide(BigDecimal.valueOf(sessions.size()), 3, RoundingMode.HALF_UP);

        return new ScaleAuditResponse(
                scale.getId(),
                scale.getBranch().getName(),
                new ScaleAuditResponse.Summary(sessions.size(), totalNetWeightTon, avg),
                sessions);
    }

    public StockEvolutionResponse getStockEvolution(UUID grainId, LocalDate from, LocalDate to) {
        final GrainEntity grain = grainRepository.findById(grainId).orElseThrow(() -> new NotFoundException("Tipo de grão", grainId));

        final List<StockEvolutionProjection> rows = reportRepository.findStockEvolution(grainId.toString(), from.atStartOfDay(), to.atTime(LocalTime.MAX));

        final List<StockEvolutionItem> evolution = new ArrayList<>();
        BigDecimal cumulative = BigDecimal.ZERO;

        for (StockEvolutionProjection p : rows) {
            cumulative = cumulative.add(p.getAddedKg());
            evolution.add(new StockEvolutionItem(p.getDate(), p.getAddedKg(), cumulative, p.getWeighingsCount()));
        }

        return new StockEvolutionResponse(grain.getId(), grain.getName(), evolution);
    }

    public List<AlertItem> getAlerts(LocalDate from, LocalDate to, AlertType type) {
        final List<AlertItem> alerts = new ArrayList<>();

        if (type == null || type == AlertType.NO_TRANSACTION) {
            reportRepository.findNoTransactionAlerts(from.atStartOfDay(), to.atTime(LocalTime.MAX))
                    .stream()
                    .map(p -> new AlertItem(
                            AlertType.NO_TRANSACTION,
                            AlertSeverity.WARNING,
                            p.getOccurredAt(),
                            p.getScaleId(),
                            p.getLicensePlate(),
                            "Pesagem registrada para placa '" + p.getLicensePlate() + "' sem transação ativa."))
                    .forEach(alerts::add);
        }

        if (type == null || type == AlertType.ANOMALOUS_WEIGHT) {
            reportRepository.findAnomalousWeightAlerts(from.atStartOfDay(), to.atTime(LocalTime.MAX))
                    .stream()
                    .map(p -> new AlertItem(
                            AlertType.ANOMALOUS_WEIGHT,
                            AlertSeverity.WARNING,
                            p.getOccurredAt(),
                            p.getScaleId(),
                            p.getLicensePlate(),
                            "Peso bruto " + p.getGrossWeightKg() + " kg excede limite físico de 100.000 kg."))
                    .forEach(alerts::add);
        }

        alerts.sort((a, b) -> b.occurredAt().compareTo(a.occurredAt()));
        return alerts;
    }

    public RealizedMarginResponse getRealizedMargin(LocalDate from, LocalDate to, UUID grainTypeId, UUID branchId) {
        final String grainStr = grainTypeId != null ? grainTypeId.toString() : null;
        final String branchStr = branchId != null ? branchId.toString() : null;

        final MarginSummaryProjection summary = reportRepository
                .findRealizedMarginSummary(from.atStartOfDay(), to.atTime(LocalTime.MAX), grainStr, branchStr)
                .orElseThrow(() -> new NotFoundException("Dados de margem para o período", from + " ~ " + to));

        final List<GrainMarginItem> byGrain = reportRepository
                .findRealizedMarginByGrain(from.atStartOfDay(), to.atTime(LocalTime.MAX), grainStr, branchStr)
                .stream()
                .map(p -> new GrainMarginItem(p.getGrainTypeName(), p.getAverageMarginPct(), p.getTotalGrossProfit()))
                .toList();

        return new RealizedMarginResponse(
                from, to,
                summary.getAverageMarginPct(),
                summary.getMinMarginPct(),
                summary.getMaxMarginPct(),
                byGrain);
    }
}
