package org.anderfolg.parkinglot.repository;

import org.anderfolg.parkinglot.domain.entity.ParkingSlot;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;
import org.anderfolg.parkinglot.domain.enums.SlotType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    List<ParkingSlot> findByLevelId(Long levelId);

    @Query("""
            SELECT s FROM ParkingSlot s
            WHERE s.slotType IN :slotTypes
              AND s.status = :status
              AND s.level.parkingLot.id = :lotId
            ORDER BY s.id ASC
            """)
    List<ParkingSlot> findAvailableCompatibleSlots(
            @Param("slotTypes") Set<SlotType> slotTypes,
            @Param("status") SlotStatus status,
            @Param("lotId") Long lotId
    );

    @Query("""
            SELECT s FROM ParkingSlot s
            WHERE s.slotType IN :slotTypes
              AND s.status = :status
            ORDER BY s.id ASC
            """)
    List<ParkingSlot> findAvailableCompatibleSlotsAnyLot(
            @Param("slotTypes") Set<SlotType> slotTypes,
            @Param("status") SlotStatus status
    );
}
