package org.anderfolg.parkinglot.service;

import lombok.RequiredArgsConstructor;
import org.anderfolg.parkinglot.domain.entity.ParkingSlot;
import org.anderfolg.parkinglot.domain.entity.ParkingTicket;
import org.anderfolg.parkinglot.domain.entity.Vehicle;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;
import org.anderfolg.parkinglot.domain.enums.VehicleType;
import org.anderfolg.parkinglot.exception.NoAvailableSlotException;
import org.anderfolg.parkinglot.exception.ResourceNotFoundException;
import org.anderfolg.parkinglot.exception.VehicleAlreadyParkedException;
import org.anderfolg.parkinglot.repository.ParkingSlotRepository;
import org.anderfolg.parkinglot.repository.ParkingTicketRepository;
import org.anderfolg.parkinglot.repository.VehicleRepository;
import org.anderfolg.parkinglot.service.fee.FeeCalculatorFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingTicketRepository ticketRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSlotRepository slotRepository;
    private final FeeCalculatorFactory feeCalculatorFactory;

    @Transactional
    public ParkingTicket checkIn(String licensePlate, VehicleType vehicleType, Long parkingLotId) {
        if (ticketRepository.existsByVehicleLicensePlateAndExitTimeIsNull(licensePlate)) {
            throw new VehicleAlreadyParkedException(
                    "Vehicle with license plate '" + licensePlate + "' is already parked");
        }

        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> vehicleRepository.save(
                        Vehicle.builder()
                                .licensePlate(licensePlate)
                                .vehicleType(vehicleType)
                                .build()
                ));

        List<ParkingSlot> candidates = parkingLotId != null
                ? slotRepository.findAvailableCompatibleSlots(
                        vehicle.getVehicleType().getCompatibleSlotTypes(), SlotStatus.AVAILABLE, parkingLotId)
                : slotRepository.findAvailableCompatibleSlotsAnyLot(
                        vehicle.getVehicleType().getCompatibleSlotTypes(), SlotStatus.AVAILABLE);

        if (candidates.isEmpty()) {
            throw new NoAvailableSlotException(
                    "No available slot for vehicle type: " + vehicle.getVehicleType());
        }

        ParkingSlot slot = candidates.get(0);
        slot.setStatus(SlotStatus.OCCUPIED);
        slotRepository.save(slot);

        ParkingTicket ticket = ParkingTicket.builder()
                .vehicle(vehicle)
                .slot(slot)
                .entryTime(LocalDateTime.now())
                .build();

        return ticketRepository.save(ticket);
    }

    @Transactional
    public ParkingTicket checkOut(Long ticketId) {
        ParkingTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        if (ticket.getExitTime() != null) {
            throw new IllegalStateException("Ticket " + ticketId + " is already checked out");
        }

        LocalDateTime exitTime = LocalDateTime.now();
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);

        BigDecimal fee = feeCalculatorFactory
                .getStrategy(ticket.getVehicle().getVehicleType())
                .calculate(duration);

        ticket.setExitTime(exitTime);
        ticket.setFee(fee);

        ParkingSlot slot = ticket.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(slot);

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<ParkingTicket> getActiveSessions() {
        return ticketRepository.findAllActiveSessions();
    }

    @Transactional(readOnly = true)
    public ParkingTicket findTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
    }
}
