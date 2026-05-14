package br.com.grainmanager.weighing.intake.cache.config;

import br.com.grainmanager.commons.redis.RedisTemplateFactory;
import br.com.grainmanager.weighing.intake.cache.WeighingReading;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;

@Configuration
public class WeighingRedisConfig {

    public static final String WEIGHING_REDIS_BEAN_NAME = "weighingRedisTemplate";

    @Bean(name = WEIGHING_REDIS_BEAN_NAME)
    public RedisTemplate<String, WeighingReading> weighingRedisTemplate(RedisConnectionFactory factory) {
        return RedisTemplateFactory.create(factory, new Jackson2JsonRedisSerializer<>(WeighingReading.class));
    }
}
