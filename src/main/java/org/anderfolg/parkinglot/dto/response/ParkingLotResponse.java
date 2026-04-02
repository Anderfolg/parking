package org.anderfolg.parkinglot.dto.response;

import lombok.Builder;
import lombok.Data;
import org.anderfolg.parkinglot.domain.entity.ParkingLot;

@Data
@Builder
public class ParkingLotResponse {
    private Long id;
    private String name;
    private String address;
    private int levelCount;

    public static ParkingLotResponse from(ParkingLot lot) {
        return ParkingLotResponse.builder()
                .id(lot.getId())
                .name(lot.getName())
                .address(lot.getAddress())
                .levelCount(lot.getLevels().size())
                .build();
    }
}
