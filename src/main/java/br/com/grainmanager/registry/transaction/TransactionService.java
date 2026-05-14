package br.com.grainmanager.registry.transaction;

import br.com.grainmanager.commons.exception.ConflictException;
import br.com.grainmanager.commons.exception.NotFoundException;
import br.com.grainmanager.registry.branch.BranchEntity;
import br.com.grainmanager.registry.branch.BranchService;
import br.com.grainmanager.registry.grain.GrainEntity;
import br.com.grainmanager.registry.grain.GrainService;
import br.com.grainmanager.registry.transaction.in.TransactionRequest;
import br.com.grainmanager.registry.transaction.model.TransactionEntity;
import br.com.grainmanager.registry.transaction.model.TransactionStatus;
import br.com.grainmanager.registry.transaction.out.TransactionResponse;
import br.com.grainmanager.registry.truck.TruckEntity;
import br.com.grainmanager.registry.truck.TruckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final TruckService truckService;
    private final GrainService grainService;
    private final BranchService branchService;

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll(TransactionStatus status, UUID branchId) {
        List<TransactionEntity> result;
        if (branchId != null && status != null) {
            result = repository.findByBranch_IdAndStatus(branchId, status);
        } else if (branchId != null) {
            result = repository.findByBranch_Id(branchId);
        } else if (status != null) {
            result = repository.findByStatus(status);
        } else {
            result = repository.findAll();
        }
        return result.stream().map(TransactionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(UUID id) {
        return TransactionResponse.from(findEntityById(id));
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        final TruckEntity truck = truckService.findEntityById(request.truckId());

        if (!truck.isActive()) {
            throw new ConflictException("Caminhão está desativado e não pode ser despachado.");
        }

        if (!repository.findActiveByTruckId(truck.getId()).isEmpty()) {
            throw new ConflictException("Caminhão '" + truck.getLicensePlate() + "' já possui uma transação ativa (DISPATCHED ou WEIGHING).");
        }

        final GrainEntity grain = grainService.findEntityById(request.grainId());
        final BranchEntity branch = branchService.findEntityById(request.branchId());

        final TransactionEntity entity = new TransactionEntity(
                null, truck, grain, branch,
                TransactionStatus.DISPATCHED,
                LocalDateTime.now(), null, null, null
        );
        return TransactionResponse.from(repository.save(entity));
    }

    public TransactionEntity findEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Transação", id));
    }
}
