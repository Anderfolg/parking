package org.anderfolg.parkinglot.dto.response;

import lombok.Builder;
import lombok.Data;
import org.anderfolg.parkinglot.domain.entity.Level;

@Data
@Builder
public class LevelResponse {
    private Long id;
    private Integer floorNumber;
    private Long parkingLotId;
    private int slotCount;

    public static LevelResponse from(Level level) {
        return LevelResponse.builder()
                .id(level.getId())
                .floorNumber(level.getFloorNumber())
                .parkingLotId(level.getParkingLot().getId())
                .slotCount(level.getSlots().size())
                .build();
    }
}
