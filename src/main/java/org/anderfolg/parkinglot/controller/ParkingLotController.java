package org.anderfolg.parkinglot.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.anderfolg.parkinglot.dto.request.AddLevelRequest;
import org.anderfolg.parkinglot.dto.request.AddSlotRequest;
import org.anderfolg.parkinglot.dto.request.CreateParkingLotRequest;
import org.anderfolg.parkinglot.dto.request.UpdateSlotStatusRequest;
import org.anderfolg.parkinglot.dto.response.LevelResponse;
import org.anderfolg.parkinglot.dto.response.ParkingLotResponse;
import org.anderfolg.parkinglot.dto.response.ParkingSlotResponse;
import org.anderfolg.parkinglot.service.LevelService;
import org.anderfolg.parkinglot.service.ParkingLotService;
import org.anderfolg.parkinglot.service.ParkingSlotService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parking-lots")
@RequiredArgsConstructor
public class ParkingLotController {

    private final ParkingLotService parkingLotService;
    private final LevelService levelService;
    private final ParkingSlotService parkingSlotService;

    // --- Parking Lot ---

    @GetMapping
    public List<ParkingLotResponse> getAllLots() {
        return parkingLotService.findAll().stream()
                .map(ParkingLotResponse::from)
                .toList();
    }

    @GetMapping("/{lotId}")
    public ParkingLotResponse getLot(@PathVariable Long lotId) {
        return ParkingLotResponse.from(parkingLotService.findById(lotId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingLotResponse createLot(@Valid @RequestBody CreateParkingLotRequest request) {
        return ParkingLotResponse.from(
                parkingLotService.create(request.getName(), request.getAddress()));
    }

    @DeleteMapping("/{lotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLot(@PathVariable Long lotId) {
        parkingLotService.delete(lotId);
    }

    // --- Levels ---

    @GetMapping("/{lotId}/levels")
    public List<LevelResponse> getLevels(@PathVariable Long lotId) {
        return levelService.findByParkingLot(lotId).stream()
                .map(LevelResponse::from)
                .toList();
    }

    @PostMapping("/{lotId}/levels")
    @ResponseStatus(HttpStatus.CREATED)
    public LevelResponse addLevel(@PathVariable Long lotId,
                                   @Valid @RequestBody AddLevelRequest request) {
        return LevelResponse.from(levelService.addLevel(lotId, request.getFloorNumber()));
    }

    @DeleteMapping("/{lotId}/levels/{levelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLevel(@PathVariable Long lotId, @PathVariable Long levelId) {
        levelService.removeLevel(lotId, levelId);
    }

    // --- Slots ---

    @GetMapping("/{lotId}/levels/{levelId}/slots")
    public List<ParkingSlotResponse> getSlots(@PathVariable Long lotId,
                                               @PathVariable Long levelId) {
        return parkingSlotService.findByLevel(levelId).stream()
                .map(ParkingSlotResponse::from)
                .toList();
    }

    @PostMapping("/{lotId}/levels/{levelId}/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSlotResponse addSlot(@PathVariable Long lotId,
                                        @PathVariable Long levelId,
                                        @Valid @RequestBody AddSlotRequest request) {
        return ParkingSlotResponse.from(
                parkingSlotService.addSlot(levelId, request.getSlotNumber(), request.getSlotType()));
    }

    @DeleteMapping("/{lotId}/levels/{levelId}/slots/{slotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSlot(@PathVariable Long lotId,
                            @PathVariable Long levelId,
                            @PathVariable Long slotId) {
        parkingSlotService.removeSlot(levelId, slotId);
    }

    @PatchMapping("/slots/{slotId}/status")
    public ParkingSlotResponse updateSlotStatus(@PathVariable Long slotId,
                                                 @Valid @RequestBody UpdateSlotStatusRequest request) {
        return ParkingSlotResponse.from(parkingSlotService.setSlotStatus(slotId, request.getStatus()));
    }
}
