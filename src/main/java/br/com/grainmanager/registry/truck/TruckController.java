package br.com.grainmanager.registry.truck;

import br.com.grainmanager.registry.truck.in.TruckRequest;
import br.com.grainmanager.registry.truck.out.TruckResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/trucks")
@RequiredArgsConstructor
public class TruckController {

    private final TruckService service;

    @GetMapping
    public List<TruckResponse> findAll(
        @RequestParam(required = false) Boolean active,
        @RequestParam(required = false) UUID branchId
    ) {
        return service.findAll(active, branchId);
    }

    @GetMapping("/{id}")
    public TruckResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<TruckResponse> create(@Valid @RequestBody TruckRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
