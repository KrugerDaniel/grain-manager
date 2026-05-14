package br.com.grainmanager.auth.scale;

import br.com.grainmanager.auth.domain.Role;
import br.com.grainmanager.auth.scale.in.ScaleAuthRequest;
import br.com.grainmanager.auth.scale.out.ScaleAuthResponse;
import br.com.grainmanager.auth.token.JwtService;
import br.com.grainmanager.auth.token.TokenRedisService;
import br.com.grainmanager.registry.scale.ScaleEntity;
import br.com.grainmanager.registry.scale.ScaleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ScaleAuthService {

    ScaleRepository scaleRepository;
    PasswordEncoder passwordEncoder;
    JwtService jwtService;
    TokenRedisService tokenRedisService;

    public ScaleAuthResponse authenticate(ScaleAuthRequest request) {
        final ScaleEntity scale = scaleRepository.findById(request.scaleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!scale.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Balança desativada");
        }

        if (!passwordEncoder.matches(request.apiKey(), scale.getApiKeyHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        String token = jwtService.generate(scale.getId(), Role.SCALE);
        tokenRedisService.store(scale.getId(), Role.SCALE, token);

        return new ScaleAuthResponse(token);
    }
}
