package vn.io.baohuynh.minibank.shared.time;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Chuyển Instant sang số micro giây kể từ Unix epoch để lưu bằng BIGINT. */
@Converter
public class EpochMicrosConverter implements AttributeConverter<Instant, Long> {

    @Override
    public Long convertToDatabaseColumn(Instant instant) {
        if (instant == null) {
            return null;
        }
        long wholeSecondsInMicros = Math.multiplyExact(instant.getEpochSecond(), 1_000_000);
        return Math.addExact(wholeSecondsInMicros, instant.getNano() / 1_000);
    }

    @Override
    public Instant convertToEntityAttribute(Long epochMicros) {
        return epochMicros == null ? null : Instant.EPOCH.plus(epochMicros, ChronoUnit.MICROS);
    }
}
