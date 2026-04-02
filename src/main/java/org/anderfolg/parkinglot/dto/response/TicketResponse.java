package org.anderfolg.parkinglot.dto.response;

import lombok.Builder;
import lombok.Data;
import org.anderfolg.parkinglot.domain.entity.ParkingTicket;
import org.anderfolg.parkinglot.domain.enums.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TicketResponse {
    private Long ticketId;
    private String licensePlate;
    private VehicleType vehicleType;
    private Long slotId;
    private String slotNumber;
    private Integer floorNumber;
    private Long parkingLotId;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Long durationMinutes;
    private BigDecimal fee;

    public static TicketResponse from(ParkingTicket ticket) {
        Long durationMinutes = null;
        if (ticket.getExitTime() != null) {
            durationMinutes = java.time.Duration
                    .between(ticket.getEntryTime(), ticket.getExitTime())
                    .toMinutes();
        }

        return TicketResponse.builder()
                .ticketId(ticket.getId())
                .licensePlate(ticket.getVehicle().getLicensePlate())
                .vehicleType(ticket.getVehicle().getVehicleType())
                .slotId(ticket.getSlot().getId())
                .slotNumber(ticket.getSlot().getSlotNumber())
                .floorNumber(ticket.getSlot().getLevel().getFloorNumber())
                .parkingLotId(ticket.getSlot().getLevel().getParkingLot().getId())
                .entryTime(ticket.getEntryTime())
                .exitTime(ticket.getExitTime())
                .durationMinutes(durationMinutes)
                .fee(ticket.getFee())
                .build();
    }
}
