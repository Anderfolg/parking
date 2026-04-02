package org.anderfolg.parkinglot.service;

import lombok.RequiredArgsConstructor;
import org.anderfolg.parkinglot.domain.entity.Level;
import org.anderfolg.parkinglot.domain.entity.ParkingLot;
import org.anderfolg.parkinglot.exception.DuplicateResourceException;
import org.anderfolg.parkinglot.exception.ResourceNotFoundException;
import org.anderfolg.parkinglot.repository.LevelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LevelService {

    private final LevelRepository levelRepository;
    private final ParkingLotService parkingLotService;

    @Transactional(readOnly = true)
    public List<Level> findByParkingLot(Long parkingLotId) {
        parkingLotService.findById(parkingLotId);
        return levelRepository.findByParkingLotId(parkingLotId);
    }

    @Transactional(readOnly = true)
    public Level findById(Long levelId) {
        return levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level not found with id: " + levelId));
    }

    @Transactional
    public Level addLevel(Long parkingLotId, Integer floorNumber) {
        ParkingLot lot = parkingLotService.findById(parkingLotId);
        if (levelRepository.existsByParkingLotIdAndFloorNumber(parkingLotId, floorNumber)) {
            throw new DuplicateResourceException(
                    "Floor " + floorNumber + " already exists in parking lot id: " + parkingLotId);
        }
        Level level = Level.builder()
                .floorNumber(floorNumber)
                .parkingLot(lot)
                .build();
        return levelRepository.save(level);
    }

    @Transactional
    public void removeLevel(Long parkingLotId, Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level not found with id: " + levelId));
        if (!level.getParkingLot().getId().equals(parkingLotId)) {
            throw new ResourceNotFoundException("Level " + levelId + " does not belong to parking lot " + parkingLotId);
        }
        levelRepository.delete(level);
    }
}
