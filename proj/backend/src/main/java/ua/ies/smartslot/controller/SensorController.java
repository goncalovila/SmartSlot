package ua.ies.smartslot.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ua.ies.smartslot.dto.SensorSpotDTO;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.repository.SpotRepository;

@RestController
@RequiredArgsConstructor
@Tag(name = "Sensores", description = "Endpoints para obter informações de sensores e IDs de lugares")
public class SensorController {

    private final SpotRepository spotRepository;

    @GetMapping("/parks/sensor/spots")
    @Operation(summary = "Obter IDs de lugares", description = "Retorna os IDs de todos os lugares registados no sistema, usados pelos sensores.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "IDs de lugares obtidos com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Long.class))),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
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
