package br.com.grainmanager.registry.scale;

import br.com.grainmanager.auth.domain.Role;
import br.com.grainmanager.auth.token.TokenRedisService;
import br.com.grainmanager.commons.exception.ConflictException;
import br.com.grainmanager.commons.exception.NotFoundException;
import br.com.grainmanager.registry.branch.BranchEntity;
import br.com.grainmanager.registry.branch.BranchService;
import br.com.grainmanager.registry.scale.in.ScaleRequest;
import br.com.grainmanager.registry.scale.out.ScaleCreatedResponse;
import br.com.grainmanager.registry.scale.out.ScaleResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ScaleService {

    ScaleRepository repository;
    BranchService branchService;
    PasswordEncoder passwordEncoder;
    TokenRedisService tokenRedisService;

    @Transactional(readOnly = true)
    public List<ScaleResponse> findAll(UUID branchId) {
        final List<ScaleEntity> result = branchId != null
                ? repository.findByBranch_Id(branchId)
                : repository.findAll();
        return result.stream().map(ScaleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ScaleResponse findById(String id) {
        return ScaleResponse.from(findEntityById(id));
    }

    @Transactional
    public ScaleCreatedResponse create(ScaleRequest request) {
        if (repository.existsById(request.id())) {
            throw new ConflictException("Já existe uma balança com o ID '" + request.id() + "'.");
        }
        final BranchEntity branch = branchService.findEntityById(request.branchId());
        final String rawKey = generateRawKey();
        final String hash = passwordEncoder.encode(rawKey);
        final ScaleEntity entity = new ScaleEntity(request.id(), branch, hash, true, null, null);
        return ScaleCreatedResponse.from(repository.save(entity), rawKey);
    }

    @Transactional
    public ScaleCreatedResponse rotateKey(String id) {
        final ScaleEntity entity = findEntityById(id);
        final String rawKey = generateRawKey();
        entity.rotateKey(passwordEncoder.encode(rawKey));
        tokenRedisService.revoke(Role.SCALE, id);
        return ScaleCreatedResponse.from(repository.save(entity), rawKey);
    }

    @Transactional
    public void deactivate(String id) {
        final ScaleEntity entity = findEntityById(id);
        if (!entity.isActive()) {
            throw new ConflictException("Balança já está desativada.");
        }
        entity.deactivate();
        repository.save(entity);
        tokenRedisService.revoke(Role.SCALE, id);
    }

    public ScaleEntity findEntityById(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Balança", id));
    }

    private String generateRawKey() {
        return "gm_" + UUID.randomUUID().toString().replace("-", "");
    }
}
