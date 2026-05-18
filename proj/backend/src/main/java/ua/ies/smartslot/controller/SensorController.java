package ua.ies.smartslot.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ua.ies.smartslot.repository.SpotRepository;

@RestController
@RequiredArgsConstructor
public class SensorController {

    private final SpotRepository spotRepository;

    @GetMapping("/parks/sensor/spot-ids")
    public ResponseEntity<List<Long>> getAllSpotIds() {
        return ResponseEntity.ok(spotRepository.findAllIds());
    }
}
