package org.anderfolg.parkinglot.service.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

/**
 * $1.00 per hour, minimum 1 hour, rounded up to the nearest hour.
 */
public class MotorcycleFeeStrategy implements FeeCalculationStrategy {

    private static final BigDecimal HOURLY_RATE = new BigDecimal("1.00");

    @Override
    public BigDecimal calculate(Duration duration) {
        long hours = (long) Math.ceil(duration.toMinutes() / 60.0);
        hours = Math.max(hours, 1);
        return HOURLY_RATE.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }
}
