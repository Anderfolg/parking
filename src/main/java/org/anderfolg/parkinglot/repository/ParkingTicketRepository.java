package org.anderfolg.parkinglot.repository;

import org.anderfolg.parkinglot.domain.entity.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    @Query("SELECT t FROM ParkingTicket t WHERE t.exitTime IS NULL")
    List<ParkingTicket> findAllActiveSessions();

    @Query("SELECT t FROM ParkingTicket t WHERE t.vehicle.licensePlate = :plate AND t.exitTime IS NULL")
    Optional<ParkingTicket> findActiveSessionByLicensePlate(@Param("plate") String licensePlate);

    boolean existsByVehicleLicensePlateAndExitTimeIsNull(String licensePlate);
}
