package org.anderfolg.parkinglot.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddLevelRequest {

    @NotNull(message = "Floor number is required")
    private Integer floorNumber;
}
