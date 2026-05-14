package br.com.grainmanager.registry.branch;

import br.com.grainmanager.commons.exception.NotFoundException;
import br.com.grainmanager.registry.branch.in.BranchRequest;
import br.com.grainmanager.registry.branch.out.BranchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository repository;

    @Transactional(readOnly = true)
    public List<BranchResponse> findAll() {
        return repository.findAll().stream().map(BranchResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BranchResponse findById(UUID id) {
        return BranchResponse.from(findEntityById(id));
    }

    @Transactional
    public BranchResponse create(BranchRequest request) {
        BranchEntity entity = new BranchEntity(null, request.name(), request.city(), request.state(), null, null);
        return BranchResponse.from(repository.save(entity));
    }

    @Transactional
    public BranchResponse update(UUID id, BranchRequest request) {
        BranchEntity entity = findEntityById(id);
        entity.update(request.name(), request.city(), request.state());
        return BranchResponse.from(repository.save(entity));
    }

    public BranchEntity findEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Filial", id));
    }
}
