package br.com.grainmanager.weighing.session;

import br.com.grainmanager.weighing.config.AsyncConfig;
import br.com.grainmanager.pricing.PricingResult;
import br.com.grainmanager.pricing.PricingService;
import br.com.grainmanager.registry.grain.GrainEntity;
import br.com.grainmanager.registry.scale.ScaleEntity;
import br.com.grainmanager.registry.scale.ScaleService;
import br.com.grainmanager.registry.transaction.TransactionRepository;
import br.com.grainmanager.registry.transaction.model.TransactionEntity;
import br.com.grainmanager.registry.truck.TruckEntity;
import br.com.grainmanager.weighing.stabilization.out.WeighingStabilizedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WeighingSessionService {

    WeighingSessionRepository sessionRepository;
    TransactionRepository transactionRepository;
    ScaleService scaleService;
    PricingService pricingService;

    @Async(AsyncConfig.SESSION_EXECUTOR)
    @EventListener
    @Transactional
    public void onStabilized(WeighingStabilizedEvent event) {
        final String idempotencyKey = buildIdempotencyKey(event);
        if (sessionRepository.existsByIdempotencyKey(idempotencyKey)) {
            log.warn("Pesagem duplicada ignorada. key={}", idempotencyKey);
            return;
        }

        final ScaleEntity scale = scaleService.findEntityById(event.scaleId());
        final Optional<TransactionEntity> activeTransaction = transactionRepository.findActiveByLicensePlate(event.licensePlate());
        if (activeTransaction.isEmpty()) {
            log.warn("Pesagem sem transação ativa. scale={} plate={}", event.scaleId(), event.licensePlate());
        }

        final TransactionEntity transaction = activeTransaction.orElse(null);
        final TruckEntity truck = transaction != null ? transaction.getTruck() : null;
        final GrainEntity grain = transaction != null ? transaction.getGrain() : null;

        final BigDecimal tareKg = truck != null ? truck.getTareKg() : BigDecimal.ZERO;
        final BigDecimal netWeightKg = event.grossWeightKg().subtract(tareKg).max(BigDecimal.ZERO);

        final BigDecimal purchasePrice = grain != null ? grain.getPurchasePrice() : BigDecimal.ZERO;
        final BigDecimal stockKg = grain != null ? grain.getStockKg() : BigDecimal.ZERO;
        final BigDecimal stockMaxKg = grain != null ? grain.getStockMaxKg() : BigDecimal.ONE;

        final PricingResult pricing = pricingService.calculate(purchasePrice, stockKg, stockMaxKg, netWeightKg);

        final LocalDateTime now = LocalDateTime.now();

        final WeighingSessionEntity session = new WeighingSessionEntity(
                null, transaction, scale, event.licensePlate(),
                event.grossWeightKg(), tareKg, netWeightKg,
                purchasePrice,
                pricing.profitMarginPct(),
                pricing.salePrice(),
                pricing.totalCost(),
                pricing.totalRevenue(),
                now, idempotencyKey
        );

        sessionRepository.save(session);

        if (grain != null) {
            grain.addStock(netWeightKg);
        }

        if (transaction != null) {
            transaction.complete(now);
        }

        log.info("Pesagem finalizada. scale={} plate={} net={}kg margin={}% key={}", event.scaleId(), event.licensePlate(), netWeightKg, pricing.profitMarginPct(), idempotencyKey);
    }

    private String buildIdempotencyKey(WeighingStabilizedEvent event) {
        long epochSecond = event.stabilizedAt().getEpochSecond();
        return event.scaleId() + ":" + event.licensePlate() + ":" + epochSecond;
    }
}
