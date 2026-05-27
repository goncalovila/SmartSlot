package ua.ies.smartslot.controller;


import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import ua.ies.smartslot.dto.*;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.ParkManagementService;
import java.util.List;


@AllArgsConstructor
@RestController
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Gestão de Parques de estacionamento", description = "Endpoints para gerir parques de estacionamento e os seus componentes")
public class ParkController {

    private final ParkManagementService parkManagementService;

    @GetMapping("/admin/parks")
    @Operation(summary = "Listar todos os parques")
    public ResponseEntity<List<ParkResponseDTO>> getAllParks() {
        return ResponseEntity.ok(parkManagementService.getAllParksDTO());
    }

    @GetMapping("/gestor/park")
    @Operation(summary = "Obter informação completa do parque")
    public ResponseEntity<ParkFullInfoDTO> getParkInfo(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(parkManagementService.getParkFullInfo(principal.getId()));
    }

    @PatchMapping("/gestor/park")
    @Operation(summary = "Atualizar detalhes do parque")
    public ResponseEntity<ParkResponseDTO> updatePark(@AuthenticationPrincipal CustomUserDetails principal,
                                                       @RequestBody UpdateParkDTO dto) {
        return ResponseEntity.ok(parkManagementService.updatePark(principal.getParkId(), dto));
    }

    @DeleteMapping("/gestor/park")
    @Operation(summary = "Remover próprio parque")
    public ResponseEntity<Void> deleteOwnPark(@AuthenticationPrincipal CustomUserDetails principal) {
        parkManagementService.deletePark(principal.getParkId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/admin/parks/{parkId}")
    @Operation(summary = "Remover parque por ID (admin)")
    public ResponseEntity<Void> deleteParkAsAdmin(@PathVariable Long parkId) {
        parkManagementService.deletePark(parkId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/gestor/parks/floors")
    @Operation(summary = "Adicionar piso a um parque")
    public ResponseEntity<FloorResponseDTO> addFloor(@AuthenticationPrincipal CustomUserDetails principal,
                                                      @RequestBody CreateFloorDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parkManagementService.addFloorToPark(principal.getParkId(), dto));
    }

    @PatchMapping("/gestor/floors/{floorId}")
    @Operation(summary = "Atualizar piso")
    public ResponseEntity<FloorResponseDTO> updateFloor(@AuthenticationPrincipal CustomUserDetails principal,
                                                         @PathVariable Long floorId,
                                                         @RequestBody UpdateFloorDTO dto) {
        return ResponseEntity.ok(parkManagementService.updateFloor(principal.getParkId(), floorId, dto));
    }

    @DeleteMapping("/gestor/floors/{floorId}")
    @Operation(summary = "Remover piso")
    public ResponseEntity<Void> deleteFloor(@AuthenticationPrincipal CustomUserDetails principal,
                                             @PathVariable Long floorId) {
        parkManagementService.deleteFloor(principal.getParkId(), floorId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/gestor/floors/{floorId}/sections")
    @Operation(summary = "Adicionar secção a um piso")
    public ResponseEntity<SectionResponseDTO> addSection(@AuthenticationPrincipal CustomUserDetails principal,
                                                          @PathVariable Long floorId,
                                                          @RequestBody CreateSectionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parkManagementService.addSectionToFloor(principal.getParkId(), floorId, dto));
    }

    @PatchMapping("/gestor/sections/{sectionId}")
    @Operation(summary = "Atualizar secção")
    public ResponseEntity<SectionResponseDTO> updateSection(@AuthenticationPrincipal CustomUserDetails principal,
                                                             @PathVariable Long sectionId,
                                                             @RequestBody UpdateSectionDTO dto) {
        return ResponseEntity.ok(parkManagementService.updateSection(principal.getParkId(), sectionId, dto));
    }

    @DeleteMapping("/gestor/sections/{sectionId}")
    @Operation(summary = "Remover secção")
    public ResponseEntity<Void> deleteSection(@AuthenticationPrincipal CustomUserDetails principal,
                                               @PathVariable Long sectionId) {
        parkManagementService.deleteSection(principal.getParkId(), sectionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/gestor/sections/{sectionId}/spots")
    @Operation(summary = "Adicionar lugares a uma secção")
    public ResponseEntity<List<SpotResponseDTO>> addSpots(@AuthenticationPrincipal CustomUserDetails principal,
                                                           @PathVariable Long sectionId,
                                                           @RequestBody List<CreateParkingSpotDTO> dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parkManagementService.addSpotToSection(principal.getParkId(), sectionId, dto));
    }

    @DeleteMapping("/gestor/spots/{spotId}")
    @Operation(summary = "Remover lugar")
    public ResponseEntity<Void> deleteSpot(@AuthenticationPrincipal CustomUserDetails principal,
                                            @PathVariable Long spotId) {
        parkManagementService.deleteSpot(principal.getParkId(), spotId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/gestor/park/visibility")
    @Operation(summary = "Atualizar visibilidade do parque", 
               description = "Permite ao gestor alternar a visibilidade do parque entre PUBLICA e PRIVADA")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Visibilidade atualizada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<VisibilityResponseDTO> updateVisibility(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody VisibilityRequestDTO request) {
        return ResponseEntity.ok(parkManagementService.updateVisibility(principal.getParkId(), request));
    }

    @PostMapping("/gestor/parks/authorized-clients")
    @Operation(summary = "Autorizar cliente", description = "Adiciona um cliente à lista de autorizados do parque privado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente autorizado com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticacao"),
        @ApiResponse(responseCode = "403", description = "Gestor não é dono do parque"),
        @ApiResponse(responseCode = "404", description = "Cliente ou parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> authorizeClient(@AuthenticationPrincipal CustomUserDetails principal,
                                                 @RequestParam String clientEmail) {
        parkManagementService.authorizeClient(principal.getParkId(), clientEmail);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/gestor/parks/authorized-clients/{clientId}")
    @Operation(summary = "Remover cliente autorizado", description = "Remove um cliente da lista de autorizados")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Cliente removido com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticacao"),
        @ApiResponse(responseCode = "403", description = "Gestor não é dono do parque"),
        @ApiResponse(responseCode = "404", description = "Cliente ou parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> removeAuthorizedClient(@AuthenticationPrincipal CustomUserDetails principal,
                                                        @PathVariable Long clientId) {
        parkManagementService.removeAuthorizedClient(principal.getParkId(), clientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/gestor/parks/authorized-clients")
    @Operation(summary = "Listar clientes autorizados", description = "Retorna a lista de clientes autorizados do parque")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtida com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticacao"),
        @ApiResponse(responseCode = "403", description = "Gestor não é dono do parque"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<List<AuthorizedClientDTO>> getAuthorizedClients(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(parkManagementService.getAuthorizedClients(principal.getParkId()));
    }

    @GetMapping("/client/parks/access")
    @Operation(summary = "Listar parques acessíveis", description = "Retorna os parques públicos e privados a que o cliente tem acesso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtida com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticacao"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<List<OccupancySummaryDTO>> getAccessibleParks(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) SpotType type) {
        return ResponseEntity.ok(parkManagementService.getAccessibleParks(principal.getId(), type));
    }

    @DeleteMapping("/client/parks/{parkId}/access")
    @Operation(summary = "Remover próprio acesso", description = "Cliente remove o seu próprio acesso a um parque privado")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Acesso removido com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticacao"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado ou cliente não tem acesso"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> removeClientAccess(@AuthenticationPrincipal CustomUserDetails principal,
                                                        @PathVariable Long parkId) {
        parkManagementService.removeAuthorizedClient(parkId, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
