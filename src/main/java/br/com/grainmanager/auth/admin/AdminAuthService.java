package br.com.grainmanager.auth.admin;

import br.com.grainmanager.auth.admin.in.AdminAuthRequest;
import br.com.grainmanager.auth.admin.out.AdminAuthResponse;
import br.com.grainmanager.auth.domain.Role;
import br.com.grainmanager.auth.token.JwtService;
import br.com.grainmanager.auth.token.TokenRedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenRedisService tokenRedisService;

    public AdminAuthResponse authenticate(AdminAuthRequest request) {
        final AdminEntity admin = adminRepository.findByUsernameAndActiveTrue(request.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!passwordEncoder.matches(request.password(), admin.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        final String token = jwtService.generate(admin.getUsername(), Role.ADMIN);
        tokenRedisService.store(admin.getUsername(), Role.ADMIN, token);

        return new AdminAuthResponse(token);
    }
}

