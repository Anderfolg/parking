package org.anderfolg.parkinglot.service;

import org.anderfolg.parkinglot.domain.entity.*;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;
import org.anderfolg.parkinglot.domain.enums.SlotType;
import org.anderfolg.parkinglot.domain.enums.VehicleType;
import org.anderfolg.parkinglot.exception.NoAvailableSlotException;
import org.anderfolg.parkinglot.exception.ResourceNotFoundException;
import org.anderfolg.parkinglot.exception.VehicleAlreadyParkedException;
import org.anderfolg.parkinglot.repository.ParkingSlotRepository;
import org.anderfolg.parkinglot.repository.ParkingTicketRepository;
import org.anderfolg.parkinglot.repository.VehicleRepository;
import org.anderfolg.parkinglot.service.fee.CarFeeStrategy;
import org.anderfolg.parkinglot.service.fee.FeeCalculatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

    @Mock
    private ParkingTicketRepository ticketRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private ParkingSlotRepository slotRepository;
    @Mock
    private FeeCalculatorFactory feeCalculatorFactory;

    @InjectMocks
    private ParkingService parkingService;

    private ParkingLot lot;
    private Level level;
    private ParkingSlot slot;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        lot = ParkingLot.builder().id(1L).name("Test Lot").address("123 Main St").build();
        level = Level.builder().id(1L).floorNumber(1).parkingLot(lot).build();
        slot = ParkingSlot.builder()
                .id(1L).slotNumber("A1").slotType(SlotType.COMPACT)
                .status(SlotStatus.AVAILABLE).level(level).build();
        vehicle = Vehicle.builder().id(1L).licensePlate("ABC-123").vehicleType(VehicleType.CAR).build();
    }

    @Test
    void checkIn_assigns_first_available_compatible_slot() {
        when(ticketRepository.existsByVehicleLicensePlateAndExitTimeIsNull("ABC-123")).thenReturn(false);
        when(vehicleRepository.findByLicensePlate("ABC-123")).thenReturn(Optional.of(vehicle));
        when(slotRepository.findAvailableCompatibleSlots(any(), eq(SlotStatus.AVAILABLE), eq(1L)))
                .thenReturn(List.of(slot));
        when(slotRepository.save(slot)).thenReturn(slot);
        when(ticketRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ParkingTicket ticket = parkingService.checkIn("ABC-123", VehicleType.CAR, 1L);

        assertThat(ticket.getVehicle().getLicensePlate()).isEqualTo("ABC-123");
        assertThat(ticket.getSlot()).isEqualTo(slot);
        assertThat(ticket.getEntryTime()).isNotNull();
        assertThat(slot.getStatus()).isEqualTo(SlotStatus.OCCUPIED);
    }

    @Test
    void checkIn_throws_when_vehicle_already_parked() {
        when(ticketRepository.existsByVehicleLicensePlateAndExitTimeIsNull("ABC-123")).thenReturn(true);

        assertThatThrownBy(() -> parkingService.checkIn("ABC-123", VehicleType.CAR, 1L))
                .isInstanceOf(VehicleAlreadyParkedException.class);
    }

    @Test
    void checkIn_throws_when_no_available_slot() {
        when(ticketRepository.existsByVehicleLicensePlateAndExitTimeIsNull("ABC-123")).thenReturn(false);
        when(vehicleRepository.findByLicensePlate("ABC-123")).thenReturn(Optional.of(vehicle));
        when(slotRepository.findAvailableCompatibleSlots(any(), any(), eq(1L)))
                .thenReturn(List.of());

        assertThatThrownBy(() -> parkingService.checkIn("ABC-123", VehicleType.CAR, 1L))
                .isInstanceOf(NoAvailableSlotException.class);
    }

    @Test
    void checkOut_calculates_fee_and_frees_slot() {
        ParkingTicket ticket = ParkingTicket.builder()
                .id(1L)
                .vehicle(vehicle)
                .slot(slot)
                .entryTime(LocalDateTime.now().minusHours(2))
                .build();
        slot.setStatus(SlotStatus.OCCUPIED);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(feeCalculatorFactory.getStrategy(VehicleType.CAR)).thenReturn(new CarFeeStrategy());
        when(slotRepository.save(slot)).thenReturn(slot);
        when(ticketRepository.save(ticket)).thenReturn(ticket);

        ParkingTicket result = parkingService.checkOut(1L);

        assertThat(result.getExitTime()).isNotNull();
        assertThat(result.getFee()).isEqualByComparingTo(new BigDecimal("4.00"));
        assertThat(slot.getStatus()).isEqualTo(SlotStatus.AVAILABLE);
    }

    @Test
    void checkOut_throws_when_ticket_not_found() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parkingService.checkOut(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void checkOut_throws_when_already_checked_out() {
        ParkingTicket ticket = ParkingTicket.builder()
                .id(1L).vehicle(vehicle).slot(slot)
                .entryTime(LocalDateTime.now().minusHours(1))
                .exitTime(LocalDateTime.now())
                .build();
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> parkingService.checkOut(1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void getActiveSessions_returns_only_open_tickets() {
        ParkingTicket active = ParkingTicket.builder()
                .id(1L).vehicle(vehicle).slot(slot)
                .entryTime(LocalDateTime.now().minusHours(1))
                .build();
        when(ticketRepository.findAllActiveSessions()).thenReturn(List.of(active));

        List<ParkingTicket> sessions = parkingService.getActiveSessions();

        assertThat(sessions).hasSize(1);
        assertThat(sessions.get(0).getExitTime()).isNull();
    }
}
