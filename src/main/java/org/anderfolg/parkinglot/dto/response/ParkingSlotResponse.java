package org.anderfolg.parkinglot.dto.response;

import lombok.Builder;
import lombok.Data;
import org.anderfolg.parkinglot.domain.entity.ParkingSlot;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;
import org.anderfolg.parkinglot.domain.enums.SlotType;

@Data
@Builder
public class ParkingSlotResponse {
    private Long id;
    private String slotNumber;
    private SlotType slotType;
    private SlotStatus status;
    private Long levelId;

    public static ParkingSlotResponse from(ParkingSlot slot) {
        return ParkingSlotResponse.builder()
                .id(slot.getId())
                .slotNumber(slot.getSlotNumber())
                .slotType(slot.getSlotType())
                .status(slot.getStatus())
                .levelId(slot.getLevel().getId())
                .build();
    }
}
