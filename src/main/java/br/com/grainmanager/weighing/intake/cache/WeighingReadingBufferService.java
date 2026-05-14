package br.com.grainmanager.weighing.intake.cache;

import br.com.grainmanager.weighing.intake.cache.config.WeighingRedisConfig;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WeighingReadingBufferService {

    static final Duration TTL = Duration.ofSeconds(120);

    RedisTemplate<String, WeighingReading> weighingRedisTemplate;

    @Autowired
    public WeighingReadingBufferService(
            @Qualifier(WeighingRedisConfig.WEIGHING_REDIS_BEAN_NAME) RedisTemplate<String, WeighingReading> weighingRedisTemplate
    ) {
        this.weighingRedisTemplate = weighingRedisTemplate;
    }

    public void push(WeighingReading reading) {
        final String key = WeighingReading.redisKey(reading.getScaleName(), reading.getLicensePlate());
        weighingRedisTemplate.opsForZSet().add(key, reading, reading.getEpochMilli());
        weighingRedisTemplate.expire(key, TTL);
    }

    public List<WeighingReading> findLastN(String scaleName, String licensePlate, int n) {
        final String key = WeighingReading.redisKey(scaleName, licensePlate);
        final Set<WeighingReading> members = weighingRedisTemplate.opsForZSet().reverseRange(key, 0, n - 1L);
        return (members == null || members.isEmpty()) ? List.of() : List.copyOf(members);
    }

    public void clear(String scaleId, String licensePlate) {
        weighingRedisTemplate.delete(WeighingReading.redisKey(scaleId, licensePlate));
    }

    public long count(String scaleId, String licensePlate) {
        final Long size = weighingRedisTemplate.opsForZSet().size(WeighingReading.redisKey(scaleId, licensePlate));
        return size != null ? size : 0L;
    }
}
