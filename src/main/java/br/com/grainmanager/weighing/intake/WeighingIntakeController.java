package br.com.grainmanager.weighing.intake;

import br.com.grainmanager.weighing.intake.in.WeighingReadingRequest;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/weighings/readings")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WeighingIntakeController {

    WeighingIntakeService service;

    @PostMapping
    public ResponseEntity<Map<String, Boolean>> receive(@Valid @RequestBody WeighingReadingRequest request) {
        service.receive(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("received", true));
    }
}

