package br.com.grainmanager.weighing.intake.cache;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WeighingReading {

    final String scaleName;
    final String licensePlate;

    @JsonProperty("weightKg")
    final BigDecimal weightKg;

    @JsonProperty("epochMilli")
    final long epochMilli;

    @JsonCreator
    public WeighingReading(
            @JsonProperty("scaleId") String scaleName,
            @JsonProperty("licensePlate") String licensePlate,
            @JsonProperty("weightKg") BigDecimal weightKg,
            @JsonProperty("epochMilli") long epochMilli) {
        this.scaleName = scaleName;
        this.licensePlate = licensePlate;
        this.weightKg = weightKg;
        this.epochMilli = epochMilli;
    }

    public static WeighingReading of(String scaleName, String licensePlate, BigDecimal weightKg) {
        return new WeighingReading(scaleName, licensePlate, weightKg, Instant.now().toEpochMilli());
    }

    public static String redisKey(String scaleName, String licensePlate) {
        return "weighing:readings:" + scaleName + ":" + licensePlate;
    }

    public Instant receivedAt() {
        return Instant.ofEpochMilli(epochMilli);
    }
}
