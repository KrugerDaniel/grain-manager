package br.com.grainmanager.auth.token;

import br.com.grainmanager.auth.config.AuthRedisConfig;
import br.com.grainmanager.auth.domain.Role;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenRedisService {

    private static final String KEY_PREFIX = "auth:token:";

    RedisTemplate<String, String> authRedisTemplate;
    JwtService jwtService;

    @Autowired
    public TokenRedisService(
            @Qualifier(AuthRedisConfig.AUTH_REDIS_BEAN_NAME) RedisTemplate<String, String> authRedisTemplate,
            JwtService jwtService
    ) {
        this.authRedisTemplate = authRedisTemplate;
        this.jwtService = jwtService;
    }

    public void store(String subject, Role role, String token) {
        authRedisTemplate.opsForValue().set(
                buildKey(role, subject),
                token,
                Duration.ofSeconds(jwtService.getExpirationSeconds())
        );
    }

    public Optional<String> find(Role role, String subject) {
        return Optional.ofNullable(authRedisTemplate.opsForValue().get(buildKey(role, subject)));
    }

    public boolean isValid(Role role, String subject, String token) {
        return find(role, subject)
                .map(stored -> stored.equals(token))
                .orElse(false);
    }

    public void revoke(Role role, String subject) {
        authRedisTemplate.delete(buildKey(role, subject));
    }

    private String buildKey(Role role, String subject) {
        return KEY_PREFIX + role.name() + ":" + subject;
    }
}

