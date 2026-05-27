package ua.ies.smartslot.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ua.ies.smartslot.dto.SensorSpotDTO;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.repository.SpotRepository;

@RestController
@RequiredArgsConstructor
public class SensorController {

    private final SpotRepository spotRepository;

    @GetMapping("/parks/sensor/spots")
    public ResponseEntity<List<SensorSpotDTO>> getSensorSpots() {
        return ResponseEntity.ok(spotRepository.findByState(SpotState.ACTIVE).stream()
                .map(spot -> new SensorSpotDTO(
                        spot.getId(),
                        spot.getSection().getFloor().getPark().getId(),
                        spot.getSection().getFloor().getPark().getOpenTime(),
                        spot.getSection().getFloor().getPark().getClosureTime(),
                        spot.isOccupied(),
                        spot.getLicensePlate()
                ))
                .toList());
    }
}
