package br.com.grainmanager.weighing.intake;

import br.com.grainmanager.registry.transaction.TransactionRepository;
import br.com.grainmanager.registry.transaction.model.TransactionStatus;
import br.com.grainmanager.weighing.config.AsyncConfig;
import br.com.grainmanager.weighing.intake.cache.WeighingReading;
import br.com.grainmanager.weighing.intake.cache.WeighingReadingBufferService;
import br.com.grainmanager.weighing.intake.in.WeighingReadingRequest;
import br.com.grainmanager.weighing.stabilization.StabilizationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WeighingIntakeService {

    WeighingReadingBufferService bufferService;
    StabilizationService stabilizationService;
    TransactionRepository transactionRepository;
    ApplicationContext applicationContext;

    public void receive(WeighingReadingRequest request) {
        bufferService.push(WeighingReading.of(request.scaleId(), request.plate(), request.weight()));

        applicationContext
                .getBean(WeighingIntakeService.class)
                .transitionToWeighing(request.plate());
        stabilizationService.evaluate(request.scaleId(), request.plate());
    }

    /**
     * RN-05: DISPATCHED → WEIGHING na primeira leitura da placa.
     * Roda no pool INTAKE_EXECUTOR e é idempotente:
     * se já estiver WEIGHING, o UPDATE não afeta nenhuma linha.
     */
    @Async(AsyncConfig.INTAKE_EXECUTOR)
    @Transactional
    public void transitionToWeighing(String licensePlate) {
        transactionRepository.findActiveByLicensePlate(licensePlate)
                .filter(t -> t.getStatus() == TransactionStatus.DISPATCHED)
                .ifPresent(t -> {
                    t.startWeighing();
                    log.info("Transação {} → WEIGHING (placa: {})", t.getId(), licensePlate);
                });
    }
}
