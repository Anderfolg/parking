package org.anderfolg.parkinglot.repository;

import org.anderfolg.parkinglot.domain.entity.Level;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LevelRepository extends JpaRepository<Level, Long> {
    List<Level> findByParkingLotId(Long parkingLotId);
    Optional<Level> findByParkingLotIdAndFloorNumber(Long parkingLotId, Integer floorNumber);
    boolean existsByParkingLotIdAndFloorNumber(Long parkingLotId, Integer floorNumber);
}
