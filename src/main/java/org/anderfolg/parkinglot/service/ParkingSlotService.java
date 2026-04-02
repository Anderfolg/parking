package org.anderfolg.parkinglot.service;

import lombok.RequiredArgsConstructor;
import org.anderfolg.parkinglot.domain.entity.Level;
import org.anderfolg.parkinglot.domain.entity.ParkingSlot;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;
import org.anderfolg.parkinglot.domain.enums.SlotType;
import org.anderfolg.parkinglot.exception.ResourceNotFoundException;
import org.anderfolg.parkinglot.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;
    private final LevelService levelService;

    @Transactional(readOnly = true)
    public List<ParkingSlot> findByLevel(Long levelId) {
        levelService.findById(levelId);
        return parkingSlotRepository.findByLevelId(levelId);
    }

    @Transactional(readOnly = true)
    public ParkingSlot findById(Long slotId) {
        return parkingSlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + slotId));
    }

    @Transactional
    public ParkingSlot addSlot(Long levelId, String slotNumber, SlotType slotType) {
        Level level = levelService.findById(levelId);
        ParkingSlot slot = ParkingSlot.builder()
                .slotNumber(slotNumber)
                .slotType(slotType)
                .status(SlotStatus.AVAILABLE)
                .level(level)
                .build();
        return parkingSlotRepository.save(slot);
    }

    @Transactional
    public void removeSlot(Long levelId, Long slotId) {
        ParkingSlot slot = findById(slotId);
        if (!slot.getLevel().getId().equals(levelId)) {
            throw new ResourceNotFoundException("Slot " + slotId + " does not belong to level " + levelId);
        }
        parkingSlotRepository.delete(slot);
    }

    @Transactional
    public ParkingSlot setSlotStatus(Long slotId, SlotStatus status) {
        ParkingSlot slot = findById(slotId);
        slot.setStatus(status);
        return parkingSlotRepository.save(slot);
    }
}
