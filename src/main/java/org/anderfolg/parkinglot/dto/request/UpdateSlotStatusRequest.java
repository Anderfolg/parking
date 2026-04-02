package org.anderfolg.parkinglot.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;

@Data
public class UpdateSlotStatusRequest {

    @NotNull(message = "Status is required")
    private SlotStatus status;
}
