package ua.ies.smartslot.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import ua.ies.smartslot.dto.FloorSelectDTO;
import ua.ies.smartslot.dto.OccupancyDashboardDTO;
import ua.ies.smartslot.dto.OccupancySummaryDTO;
import ua.ies.smartslot.dto.SpotDetailsDTO;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.OccupancyService;
import ua.ies.smartslot.service.ParkManagementService;

import java.util.List;

@AllArgsConstructor
@RestController
@Tag(name = "Ocupação", description = "Endpoints de ocupação e dashboards públicos e de gestores")
public class OccupancyController {
    private final OccupancyService occupancyService;
    private final ParkManagementService parkManagementService;

    @GetMapping("/parks/public")
    @Operation(summary = "Listar parques públicos com ocupação", description = "Retorna a ocupação simplificada de todos os parques públicos, podendo ser filtrada por tipo de lugar.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de parques públicos obtida com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OccupancySummaryDTO.class))),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<List<OccupancySummaryDTO>> getAllPublicParks(@RequestParam(required = false) SpotType type) {
        return new ResponseEntity<>(occupancyService.getAllPublicParksOccupancySimple(type), HttpStatus.OK);
    }

    @GetMapping("/parks/{id}/dashboard")
    @Operation(summary = "Obter dashboard público de um parque", description = "Retorna o dashboard de ocupação simplificado para um parque público pelo seu ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dashboard do parque obtido com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OccupancyDashboardDTO.class))),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<OccupancyDashboardDTO> getParkSimplifiedDashboardByParkId(@PathVariable Long id){
        return new ResponseEntity<>(occupancyService.getParkOccupancyByIdSimple(id), HttpStatus.OK);
    }

    @GetMapping("/gestor/dashboard")
    @Operation(summary = "Obter dashboard detalhado do gestor", description = "Retorna o dashboard de ocupação detalhado do parque gerido pelo gestor autenticado.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dashboard detalhado obtido com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OccupancyDashboardDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OccupancyDashboardDTO> getParkDetailedDashboardByGestorId(
            @AuthenticationPrincipal CustomUserDetails principal) {

        Park park = parkManagementService.getParkByManagerId(principal.getId());
        return new ResponseEntity<>(
                occupancyService.getParkOccupancyByIdDetailed(park.getId()), HttpStatus.OK);
    }

    @GetMapping("/gestor/floors")
        @Operation(summary = "Listar pisos do parque do gestor", description = "Retorna a lista de pisos do parque associado ao gestor autenticado.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pisos obtida com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = FloorSelectDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<FloorSelectDTO>> getParkFloors(
            @AuthenticationPrincipal CustomUserDetails principal) {

        Park park = parkManagementService.getParkByManagerId(principal.getId());
        return new ResponseEntity<>(
                parkManagementService.getParkFloors(park.getId()), HttpStatus.OK);
    }

    @GetMapping("/gestor/floor/{floorId}")
    @Operation(summary = "Obter detalhes de um piso", description = "Retorna a lista de lugares e detalhes de um piso específico do parque do gestor.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Detalhes do piso obtidos com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SpotDetailsDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<SpotDetailsDTO>> getParkFloorDetails(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long floorId) {

        Park park = parkManagementService.getParkByManagerId(principal.getId());

        return new ResponseEntity<>(
                parkManagementService.getParkFloorSpotsDetailsForManager(floorId, park.getId()), HttpStatus.OK);
    }


}
