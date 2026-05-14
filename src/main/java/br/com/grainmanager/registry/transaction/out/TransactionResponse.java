package br.com.grainmanager.registry.transaction.out;

import br.com.grainmanager.registry.branch.out.BranchResponse;
import br.com.grainmanager.registry.grain.out.GrainResponse;
import br.com.grainmanager.registry.transaction.model.TransactionEntity;
import br.com.grainmanager.registry.transaction.model.TransactionStatus;
import br.com.grainmanager.registry.truck.out.TruckResponse;

import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        TruckResponse truck,
        GrainResponse grain,
        BranchResponse branch,
        TransactionStatus status,
        LocalDateTime dispatchedAt,
        LocalDateTime completedAt
) {
    public static TransactionResponse from(TransactionEntity e) {
        return new TransactionResponse(
                e.getId(),
                TruckResponse.from(e.getTruck()),
                GrainResponse.from(e.getGrain()),
                BranchResponse.from(e.getBranch()),
                e.getStatus(),
                e.getDispatchedAt(),
                e.getCompletedAt()
        );
    }
}

