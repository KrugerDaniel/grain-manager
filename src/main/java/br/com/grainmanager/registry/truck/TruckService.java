package br.com.grainmanager.registry.truck;

import br.com.grainmanager.commons.exception.ConflictException;
import br.com.grainmanager.commons.exception.NotFoundException;
import br.com.grainmanager.registry.branch.BranchEntity;
import br.com.grainmanager.registry.branch.BranchService;
import br.com.grainmanager.registry.truck.in.TruckRequest;
import br.com.grainmanager.registry.truck.out.TruckResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TruckService {

    TruckRepository repository;
    BranchService branchService;

    @Transactional(readOnly = true)
    public List<TruckResponse> findAll(Boolean active, UUID branchId) {
        List<TruckEntity> result;
        if (branchId != null && active != null && active) {
            result = repository.findByActiveTrueAndBranch_Id(branchId);
        } else if (branchId != null) {
            result = repository.findByBranch_Id(branchId);
        } else if (Boolean.TRUE.equals(active)) {
            result = repository.findByActiveTrue();
        } else {
            result = repository.findAll();
        }
        return result.stream().map(TruckResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TruckResponse findById(UUID id) {
        return TruckResponse.from(findEntityById(id));
    }

    @Transactional
    public TruckResponse create(TruckRequest request) {
        if (repository.existsByLicensePlateIgnoreCase(request.licensePlate())) {
            throw new ConflictException("Já existe um caminhão com a placa '" + request.licensePlate() + "'.");
        }
        final BranchEntity branch = branchService.findEntityById(request.branchId());
        final TruckEntity entity = new TruckEntity(
                null, request.licensePlate().toUpperCase(), request.tareKg(), branch, true, null, null
        );
        return TruckResponse.from(repository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        final TruckEntity entity = findEntityById(id);
        if (!entity.isActive()) {
            throw new ConflictException("Caminhão já está desativado.");
        }
        if (repository.hasActiveTransaction(id)) {
            throw new ConflictException(
                    "Caminhão não pode ser desativado pois possui uma transação ativa (DISPATCHED ou WEIGHING).");
        }
        entity.deactivate();
        repository.save(entity);
    }

    public TruckEntity findEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Caminhão", id));
    }
}
