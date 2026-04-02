package org.anderfolg.parkinglot.service;

import lombok.RequiredArgsConstructor;
import org.anderfolg.parkinglot.domain.entity.ParkingLot;
import org.anderfolg.parkinglot.exception.DuplicateResourceException;
import org.anderfolg.parkinglot.exception.ResourceNotFoundException;
import org.anderfolg.parkinglot.repository.ParkingLotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingLotService {

    private final ParkingLotRepository parkingLotRepository;

    @Transactional(readOnly = true)
    public List<ParkingLot> findAll() {
        return parkingLotRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ParkingLot findById(Long id) {
        return parkingLotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found with id: " + id));
    }

    @Transactional
    public ParkingLot create(String name, String address) {
        if (parkingLotRepository.existsByName(name)) {
            throw new DuplicateResourceException("Parking lot with name '" + name + "' already exists");
        }
        ParkingLot lot = ParkingLot.builder()
                .name(name)
                .address(address)
                .build();
        return parkingLotRepository.save(lot);
    }

    @Transactional
    public void delete(Long id) {
        if (!parkingLotRepository.existsById(id)) {
            throw new ResourceNotFoundException("Parking lot not found with id: " + id);
        }
        parkingLotRepository.deleteById(id);
    }
}
