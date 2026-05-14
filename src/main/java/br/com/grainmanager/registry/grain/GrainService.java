package br.com.grainmanager.registry.grain;

import br.com.grainmanager.commons.exception.ConflictException;
import br.com.grainmanager.commons.exception.NotFoundException;
import br.com.grainmanager.registry.grain.in.GrainPriceRequest;
import br.com.grainmanager.registry.grain.in.GrainRequest;
import br.com.grainmanager.registry.grain.out.GrainResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrainService {

    GrainRepository repository;

    @Transactional(readOnly = true)
    public List<GrainResponse> findAll() {
        return repository.findAll().stream().map(GrainResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public GrainResponse findById(UUID id) {
        return GrainResponse.from(findEntityById(id));
    }

    @Transactional
    public GrainResponse create(GrainRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Já existe um tipo de grão com o nome '" + request.name() + "'.");
        }
        final GrainEntity entity = new GrainEntity(
                null, request.name(), request.purchasePrice(),
                BigDecimal.ZERO, request.stockMaxKg(), null, null
        );
        return GrainResponse.from(repository.save(entity));
    }

    @Transactional
    public GrainResponse update(UUID id, GrainRequest request) {
        final GrainEntity entity = findEntityById(id);
        repository.findByNameIgnoreCaseAndIdNot(request.name(), id).ifPresent(e -> {
            throw new ConflictException("Já existe um tipo de grão com o nome '" + request.name() + "'.");
        });
        if (request.stockMaxKg().compareTo(entity.getStockKg()) < 0) {
            throw new ConflictException(
                    "Estoque máximo não pode ser menor que o estoque atual (" + entity.getStockKg() + " kg).");
        }
        entity.update(request.name(), request.purchasePrice(), request.stockMaxKg());
        return GrainResponse.from(repository.save(entity));
    }

    @Transactional
    public GrainResponse updatePrice(UUID id, GrainPriceRequest request) {
        final GrainEntity entity = findEntityById(id);
        entity.updatePrice(request.purchasePrice());
        return GrainResponse.from(repository.save(entity));
    }

    public GrainEntity findEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Tipo de grão", id));
    }
}
