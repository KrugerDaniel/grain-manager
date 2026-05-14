package br.com.grainmanager.auth.admin;

import br.com.grainmanager.auth.admin.in.AdminAuthRequest;
import br.com.grainmanager.auth.admin.out.AdminAuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService service;

    @PostMapping
    public ResponseEntity<AdminAuthResponse> authenticate(@Valid @RequestBody AdminAuthRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }
}
