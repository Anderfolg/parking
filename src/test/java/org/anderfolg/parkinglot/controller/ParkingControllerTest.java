package org.anderfolg.parkinglot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.anderfolg.parkinglot.domain.entity.*;
import org.anderfolg.parkinglot.domain.enums.SlotStatus;
import org.anderfolg.parkinglot.domain.enums.SlotType;
import org.anderfolg.parkinglot.domain.enums.VehicleType;
import org.anderfolg.parkinglot.dto.request.CheckInRequest;
import org.anderfolg.parkinglot.exception.NoAvailableSlotException;
import org.anderfolg.parkinglot.exception.VehicleAlreadyParkedException;
import org.anderfolg.parkinglot.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ParkingController.class)
class ParkingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ParkingService parkingService;

    private ParkingTicket sampleTicket;

    @BeforeEach
    void setUp() {
        ParkingLot lot = ParkingLot.builder().id(1L).name("Lot A").address("Addr").build();
        Level level = Level.builder().id(1L).floorNumber(1).parkingLot(lot).build();
        ParkingSlot slot = ParkingSlot.builder()
                .id(1L).slotNumber("A1").slotType(SlotType.COMPACT)
                .status(SlotStatus.OCCUPIED).level(level).build();
        Vehicle vehicle = Vehicle.builder().id(1L).licensePlate("ABC-123").vehicleType(VehicleType.CAR).build();

        sampleTicket = ParkingTicket.builder()
                .id(1L).vehicle(vehicle).slot(slot)
                .entryTime(LocalDateTime.now().minusHours(2))
                .build();
    }

    @Test
    void checkIn_returns_201_with_ticket() throws Exception {
        when(parkingService.checkIn(eq("ABC-123"), eq(VehicleType.CAR), isNull()))
                .thenReturn(sampleTicket);

        CheckInRequest request = new CheckInRequest();
        request.setLicensePlate("ABC-123");
        request.setVehicleType(VehicleType.CAR);

        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketId").value(1))
                .andExpect(jsonPath("$.licensePlate").value("ABC-123"))
                .andExpect(jsonPath("$.vehicleType").value("CAR"));
    }

    @Test
    void checkIn_returns_409_when_vehicle_already_parked() throws Exception {
        when(parkingService.checkIn(any(), any(), any()))
                .thenThrow(new VehicleAlreadyParkedException("Already parked"));

        CheckInRequest request = new CheckInRequest();
        request.setLicensePlate("ABC-123");
        request.setVehicleType(VehicleType.CAR);

        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void checkIn_returns_422_when_no_slot_available() throws Exception {
        when(parkingService.checkIn(any(), any(), any()))
                .thenThrow(new NoAvailableSlotException("No slots"));

        CheckInRequest request = new CheckInRequest();
        request.setLicensePlate("ABC-123");
        request.setVehicleType(VehicleType.CAR);

        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void checkIn_returns_400_when_request_invalid() throws Exception {
        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkOut_returns_ticket_with_fee() throws Exception {
        sampleTicket.setExitTime(LocalDateTime.now());
        sampleTicket.setFee(new BigDecimal("4.00"));
        sampleTicket.getSlot().setStatus(SlotStatus.AVAILABLE);

        when(parkingService.checkOut(1L)).thenReturn(sampleTicket);

        mockMvc.perform(post("/api/v1/parking/check-out/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fee").value(4.00))
                .andExpect(jsonPath("$.exitTime").isNotEmpty());
    }

    @Test
    void getActiveSessions_returns_list() throws Exception {
        when(parkingService.getActiveSessions()).thenReturn(List.of(sampleTicket));

        mockMvc.perform(get("/api/v1/parking/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].licensePlate").value("ABC-123"));
    }
}
