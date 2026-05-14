package br.com.grainmanager.registry.scale;

import br.com.grainmanager.registry.scale.in.ScaleRequest;
import br.com.grainmanager.registry.scale.out.ScaleCreatedResponse;
import br.com.grainmanager.registry.scale.out.ScaleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/scales")
@RequiredArgsConstructor
public class ScaleController {

    private final ScaleService service;

    @GetMapping
    public List<ScaleResponse> findAll(@RequestParam(required = false) UUID branchId) {
        return service.findAll(branchId);
    }

    @GetMapping("/{id}")
    public ScaleResponse findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ScaleCreatedResponse> create(@Valid @RequestBody ScaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PostMapping("/{id}/rotate-key")
    public ScaleCreatedResponse rotateKey(@PathVariable String id) {
        return service.rotateKey(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable String id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
