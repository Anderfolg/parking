package org.anderfolg.parkinglot.service.fee;

import org.anderfolg.parkinglot.domain.enums.VehicleType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FeeCalculatorFactory {

    private static final Map<VehicleType, FeeCalculationStrategy> STRATEGIES = Map.of(
            VehicleType.MOTORCYCLE, new MotorcycleFeeStrategy(),
            VehicleType.CAR, new CarFeeStrategy(),
            VehicleType.TRUCK, new TruckFeeStrategy()
    );

    public FeeCalculationStrategy getStrategy(VehicleType vehicleType) {
        FeeCalculationStrategy strategy = STRATEGIES.get(vehicleType);
        if (strategy == null) {
            throw new IllegalArgumentException("No fee strategy registered for vehicle type: " + vehicleType);
        }
        return strategy;
    }
}
