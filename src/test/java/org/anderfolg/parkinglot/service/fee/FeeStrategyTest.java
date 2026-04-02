package org.anderfolg.parkinglot.service.fee;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class FeeStrategyTest {

    private final MotorcycleFeeStrategy motorcycleStrategy = new MotorcycleFeeStrategy();
    private final CarFeeStrategy carStrategy = new CarFeeStrategy();
    private final TruckFeeStrategy truckStrategy = new TruckFeeStrategy();

    @ParameterizedTest(name = "Motorcycle: {0} min => ${1}")
    @CsvSource({
            "0, 1.00",
            "30, 1.00",
            "60, 1.00",
            "61, 2.00",
            "120, 2.00",
            "121, 3.00"
    })
    void motorcycle_fee_rounds_up_to_nearest_hour(long minutes, String expectedFee) {
        BigDecimal fee = motorcycleStrategy.calculate(Duration.ofMinutes(minutes));
        assertThat(fee).isEqualByComparingTo(new BigDecimal(expectedFee));
    }

    @ParameterizedTest(name = "Car: {0} min => ${1}")
    @CsvSource({
            "0, 2.00",
            "60, 2.00",
            "61, 4.00",
            "120, 4.00",
            "180, 6.00"
    })
    void car_fee_rounds_up_to_nearest_hour(long minutes, String expectedFee) {
        BigDecimal fee = carStrategy.calculate(Duration.ofMinutes(minutes));
        assertThat(fee).isEqualByComparingTo(new BigDecimal(expectedFee));
    }

    @ParameterizedTest(name = "Truck: {0} min => ${1}")
    @CsvSource({
            "0, 3.00",
            "60, 3.00",
            "61, 6.00",
            "120, 6.00",
            "240, 12.00"
    })
    void truck_fee_rounds_up_to_nearest_hour(long minutes, String expectedFee) {
        BigDecimal fee = truckStrategy.calculate(Duration.ofMinutes(minutes));
        assertThat(fee).isEqualByComparingTo(new BigDecimal(expectedFee));
    }

    @Test
    void minimum_fee_is_one_period_even_for_zero_duration() {
        assertThat(motorcycleStrategy.calculate(Duration.ZERO))
                .isEqualByComparingTo("1.00");
        assertThat(carStrategy.calculate(Duration.ZERO))
                .isEqualByComparingTo("2.00");
        assertThat(truckStrategy.calculate(Duration.ZERO))
                .isEqualByComparingTo("3.00");
    }
}
