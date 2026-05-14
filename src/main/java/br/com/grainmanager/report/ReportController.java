package br.com.grainmanager.report;

import br.com.grainmanager.report.dto.*;
import br.com.grainmanager.report.dto.AlertItem.AlertType;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService service;

    @GetMapping("/profit-by-period")
    public List<PeriodReportItem> profitByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "DAY") GroupBy groupBy,
            @RequestParam(required = false) UUID branchId
    ) {
        return service.getProfitByPeriod(from, to, groupBy, branchId);
    }

    @GetMapping("/profit-by-branch")
    public List<BranchProfitItem> profitByBranch(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.getProfitByBranch(from, to);
    }

    @GetMapping("/profit-by-grain")
    public List<GrainProfitItem> profitByGrain(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID branchId
    ) {
        return service.getProfitByGrain(from, to, branchId);
    }

    @GetMapping("/truck-ranking")
    public List<TruckRankingItem> truckRanking(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return service.getTruckRanking(from, to, branchId, limit);
    }

    @GetMapping("/scale-audit")
    public ScaleAuditResponse scaleAudit(
            @RequestParam String scaleId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.getScaleAudit(scaleId, from, to);
    }

    @GetMapping("/stock-evolution")
    public StockEvolutionResponse stockEvolution(
            @RequestParam UUID grainId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.getStockEvolution(grainId, from, to);
    }

    @GetMapping("/alerts")
    public List<AlertItem> alerts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) AlertType type
    ) {
        return service.getAlerts(from, to, type);
    }

    @GetMapping("/realized-margin")
    public RealizedMarginResponse realizedMargin(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID grainTypeId,
            @RequestParam(required = false) UUID branchId
    ) {
        return service.getRealizedMargin(from, to, grainTypeId, branchId);
    }
}

