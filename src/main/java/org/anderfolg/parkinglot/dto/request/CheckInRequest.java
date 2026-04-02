package org.anderfolg.parkinglot.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.anderfolg.parkinglot.domain.enums.VehicleType;

@Data
public class CheckInRequest {

    @NotBlank(message = "License plate is required")
    private String licensePlate;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    private Long parkingLotId;
}
