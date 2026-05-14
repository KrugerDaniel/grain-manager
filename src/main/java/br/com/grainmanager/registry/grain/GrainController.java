package br.com.grainmanager.registry.grain;

import br.com.grainmanager.registry.grain.in.GrainPriceRequest;
import br.com.grainmanager.registry.grain.in.GrainRequest;
import br.com.grainmanager.registry.grain.out.GrainResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/grain")
@RequiredArgsConstructor
public class GrainController {

    private final GrainService service;

    @GetMapping
    public List<GrainResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public GrainResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<GrainResponse> create(@Valid @RequestBody GrainRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public GrainResponse update(@PathVariable UUID id, @Valid @RequestBody GrainRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/price")
    public GrainResponse updatePrice(@PathVariable UUID id, @Valid @RequestBody GrainPriceRequest request) {
        return service.updatePrice(id, request);
    }
}
