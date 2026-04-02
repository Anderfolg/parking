package org.anderfolg.parkinglot.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.anderfolg.parkinglot.dto.request.CheckInRequest;
import org.anderfolg.parkinglot.dto.response.TicketResponse;
import org.anderfolg.parkinglot.service.ParkingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parking")
@RequiredArgsConstructor
public class ParkingController {

    private final ParkingService parkingService;

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse checkIn(@Valid @RequestBody CheckInRequest request) {
        return TicketResponse.from(parkingService.checkIn(
                request.getLicensePlate(),
                request.getVehicleType(),
                request.getParkingLotId()
        ));
    }

    @PostMapping("/check-out/{ticketId}")
    public TicketResponse checkOut(@PathVariable Long ticketId) {
        return TicketResponse.from(parkingService.checkOut(ticketId));
    }

    @GetMapping("/sessions")
    public List<TicketResponse> getActiveSessions() {
        return parkingService.getActiveSessions().stream()
                .map(TicketResponse::from)
                .toList();
    }

    @GetMapping("/tickets/{ticketId}")
    public TicketResponse getTicket(@PathVariable Long ticketId) {
        return TicketResponse.from(parkingService.findTicketById(ticketId));
    }
}
