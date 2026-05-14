package br.com.grainmanager.auth.config;

import br.com.grainmanager.commons.redis.RedisTemplateFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class AuthRedisConfig {

    public static final String AUTH_REDIS_BEAN_NAME = "authRedisTemplate";

    @Bean(name = AUTH_REDIS_BEAN_NAME)
    public RedisTemplate<String, String> authRedisTemplate(RedisConnectionFactory factory) {
        return RedisTemplateFactory.create(factory, new StringRedisSerializer());
    }
}

