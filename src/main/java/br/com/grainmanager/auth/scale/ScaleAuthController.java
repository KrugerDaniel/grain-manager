package br.com.grainmanager.auth.scale;

import br.com.grainmanager.auth.scale.in.ScaleAuthRequest;
import br.com.grainmanager.auth.scale.out.ScaleAuthResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/scale")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ScaleAuthController {

    ScaleAuthService service;

    @PostMapping
    public ResponseEntity<ScaleAuthResponse> authenticate(@Valid @RequestBody ScaleAuthRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }
}
