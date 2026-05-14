package br.com.grainmanager.weighing.stabilization;

import br.com.grainmanager.weighing.config.AsyncConfig;
import br.com.grainmanager.weighing.intake.cache.WeighingReading;
import br.com.grainmanager.weighing.intake.cache.WeighingReadingBufferService;
import br.com.grainmanager.weighing.stabilization.out.WeighingStabilizedEvent;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

/**
 * Implementa o algoritmo de janela deslizante com coeficiente de variação (CV).
 *
 * Roda no pool INTAKE_EXECUTOR — nunca bloqueia threads do pool de sessão.
 */
@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StabilizationService {

    static final MathContext MC = MathContext.DECIMAL64; // Precisa de tudo isso?

    WeighingReadingBufferService bufferService;
    ApplicationEventPublisher eventPublisher;
    int windowSize;
    BigDecimal stdDevThresholdPct;

    @Autowired
    public StabilizationService(
            WeighingReadingBufferService bufferService,
            ApplicationEventPublisher eventPublisher,
            @Value("${weighing.stabilization.window-size:20}") int windowSize,
            @Value("${weighing.stabilization.std-dev-threshold-pct:0.5}") BigDecimal stdDevThresholdPct) {
        this.bufferService = bufferService;
        this.eventPublisher = eventPublisher;
        this.windowSize = windowSize;
        this.stdDevThresholdPct = stdDevThresholdPct;
    }

    @Async(AsyncConfig.INTAKE_EXECUTOR)
    public void evaluate(String scaleId, String licensePlate) {
        final List<WeighingReading> window = bufferService.findLastN(scaleId, licensePlate, windowSize);

        if (window.size() < windowSize) {
            log.debug("Buffer insuficiente [{}/{}] para {}/{}", window.size(), windowSize, scaleId, licensePlate);
            return;
        }

        final List<BigDecimal> weights = window.stream().map(WeighingReading::getWeightKg).toList();

        final BigDecimal mean = calculateMean(weights);
        final BigDecimal standardDeviation = calculateStandardDeviation(weights, mean);
        final BigDecimal variationCoefficient = standardDeviation.divide(mean, MC).multiply(BigDecimal.valueOf(100), MC);

        log.debug("Estabilização [{}/{}]: μ={} σ={} CV={}%", scaleId, licensePlate, mean, standardDeviation, variationCoefficient);

        if (variationCoefficient.compareTo(stdDevThresholdPct) <= 0) {
            log.info("Peso estabilizado [{}/{}]: {}kg (CV={}%)", scaleId, licensePlate, mean, variationCoefficient);
            bufferService.clear(scaleId, licensePlate);
            eventPublisher.publishEvent(new WeighingStabilizedEvent(scaleId, licensePlate, mean.setScale(3, RoundingMode.HALF_UP), Instant.now()));
        }
    }

    private BigDecimal calculateMean(List<BigDecimal> values) {
        return values.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), MC);
    }

    private BigDecimal calculateStandardDeviation(List<BigDecimal> values, BigDecimal mean) {
        final BigDecimal sumSquaredDiff = values.stream()
                .map(v -> v.subtract(mean, MC).pow(2, MC))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sumSquaredDiff.divide(BigDecimal.valueOf(values.size()), MC).sqrt(MC);
    }
}

