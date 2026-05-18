package ua.ies.smartslot.controller;

<<<<<<< HEAD
import lombok.AllArgsConstructor;
import ua.ies.smartslot.service.ParkManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import ua.ies.smartslot.dto.ParkResponseDTO;
import ua.ies.smartslot.dto.FloorResponseDTO;
import ua.ies.smartslot.dto.ParkFullInfoDTO;
import ua.ies.smartslot.dto.SpotResponseDTO;
import ua.ies.smartslot.dto.UpdateFloorDTO;
import ua.ies.smartslot.dto.UpdateParkDTO;
import ua.ies.smartslot.dto.UpdateSectionDTO;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.dto.CreateParkingSpotDTO;
import ua.ies.smartslot.dto.CreateFloorDTO;
import ua.ies.smartslot.dto.CreateSectionDTO;
import ua.ies.smartslot.dto.SectionResponseDTO;
import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;



@AllArgsConstructor
@RestController
@Tag(name = "Gestão de Parques de estacionamento", description = "Endpoints para criar e gerir os parques de estacionamento e as suas components: piso, secção e lugares")
public class ParkController {
    private final ParkManagementService parkManagementService;

    //Gestão de Parques

    @GetMapping("/admin/parks")
    @Operation(summary = "Listar todos os parques", description = "Retorna a lista de todos os parques para gestão do administrador da plataforma.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de parques retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ParkResponseDTO.class)))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<List<ParkResponseDTO>> getMyParks() {
        return ResponseEntity.ok(parkManagementService.getAllParksDTO());
    }

    @PatchMapping("/gestor/park")
    @Operation(summary = "Atualizar detalhes do parque", description = "Permite editar as informações gerais de um parque existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Parque atualizado com sucesso", content = @Content(schema = @Schema(implementation = ParkResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })    
    public ResponseEntity<ParkResponseDTO> updatePark(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody UpdateParkDTO dto) {
        return ResponseEntity.ok(parkManagementService.updatePark(principal.getParkId(), dto));
    }

    @DeleteMapping("/gestor/park/remove")
    @Operation(summary = "Remover parque", description = "Elimina um parque do sistema, eliminando os pisos, secções e lugares do mesmo.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Parque removido com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> deleteAdminPark(@AuthenticationPrincipal CustomUserDetails principal) {
=======

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ua.ies.smartslot.dto.*;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.ParkManagementService;
import java.util.List;


@AllArgsConstructor
@RestController
public class ParkController {

    private final ParkManagementService parkManagementService;

    @GetMapping("/admin/parks")
    public ResponseEntity<List<ParkResponseDTO>> getAllParks() {
        return ResponseEntity.ok(parkManagementService.getAllParksDTO());
    }

    @GetMapping("/gestor/park")
    public ResponseEntity<ParkFullInfoDTO> getParkInfo(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(parkManagementService.getParkFullInfo(principal.getId()));
    }

    @PatchMapping("/gestor/park")
    public ResponseEntity<ParkResponseDTO> updatePark(@AuthenticationPrincipal CustomUserDetails principal,
                                                       @RequestBody UpdateParkDTO dto) {
        return ResponseEntity.ok(parkManagementService.updatePark(principal.getParkId(), dto));
    }

    @DeleteMapping("/gestor/park")
    public ResponseEntity<Void> deleteOwnPark(@AuthenticationPrincipal CustomUserDetails principal) {
>>>>>>> origin/develop
        parkManagementService.deletePark(principal.getParkId());
        return ResponseEntity.noContent().build();
    }

<<<<<<< HEAD
    @DeleteMapping("/admin/park/{parkId}/remove")
    @Operation(summary = "Remover parque", description = "Elimina um parque do sistema, eliminando os pisos, secções e lugares do mesmo.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Parque removido com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> deleteManagerPark(@PathVariable Long parkId) {
=======
    @DeleteMapping("/admin/parks/{parkId}")
    public ResponseEntity<Void> deleteParkAsAdmin(@PathVariable Long parkId) {
>>>>>>> origin/develop
        parkManagementService.deletePark(parkId);
        return ResponseEntity.noContent().build();
    }

<<<<<<< HEAD
    @GetMapping("/gestor/park")
    @Operation(summary = "Obter dados completos de um parque", description = "Devolve a informação completa de um parque de estacionamento, assim como dos pisos, secções e lugares.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Parque atualizado com sucesso", content = @Content(schema = @Schema(implementation = ParkResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })    
    public ResponseEntity<ParkFullInfoDTO> getParkFullInfo(@AuthenticationPrincipal CustomUserDetails principal){
        return ResponseEntity.ok(parkManagementService.getParkFullInfo(principal.getId()));
    }

    //Gestão de Pisos
    @PostMapping("/gestor/parks/floors")
    @Operation(summary = "Adicionar piso a um parque", description = "Cria um novo piso dentro da hierarquia de um parque específico.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Piso adicionado com sucesso", content = @Content(schema = @Schema(implementation = FloorResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<FloorResponseDTO> addFloor(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody CreateFloorDTO dto) {
        return new ResponseEntity<>(parkManagementService.addFloorToPark(principal.getParkId(), dto), HttpStatus.CREATED);
    }

    @PatchMapping("/gestor/floors/{floorId}")
    @Operation(summary = "Atualizar nome do piso", description = "Altera a designação/nome de um piso existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Piso atualizado com sucesso", content = @Content(schema = @Schema(implementation = FloorResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<FloorResponseDTO> updateFloor(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long floorId, @RequestBody UpdateFloorDTO floorDTO) {
        return ResponseEntity.ok(parkManagementService.updateFloor(principal.getParkId(), floorId, floorDTO));
    }

    @DeleteMapping("/gestor/floors/{floorId}")
    @Operation(summary = "Remover piso", description = "Elimina um piso e as suas secções dependentes.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Piso removido com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> deleteFloor(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long floorId) {
=======
    @PostMapping("/gestor/parks/floors")
    public ResponseEntity<FloorResponseDTO> addFloor(@AuthenticationPrincipal CustomUserDetails principal,
                                                      @RequestBody CreateFloorDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parkManagementService.addFloorToPark(principal.getParkId(), dto));
    }

    @PatchMapping("/gestor/floors/{floorId}")
    public ResponseEntity<FloorResponseDTO> updateFloor(@AuthenticationPrincipal CustomUserDetails principal,
                                                         @PathVariable Long floorId,
                                                         @RequestBody UpdateFloorDTO dto) {
        return ResponseEntity.ok(parkManagementService.updateFloor(principal.getParkId(), floorId, dto));
    }

    @DeleteMapping("/gestor/floors/{floorId}")
    public ResponseEntity<Void> deleteFloor(@AuthenticationPrincipal CustomUserDetails principal,
                                             @PathVariable Long floorId) {
>>>>>>> origin/develop
        parkManagementService.deleteFloor(principal.getParkId(), floorId);
        return ResponseEntity.noContent().build();
    }

<<<<<<< HEAD
    //Gestão de Secções

    @PostMapping("/gestor/floors/{floorId}/sections")
    @Operation(summary = "Adicionar secção a um piso", description = "Cria uma nova secção (ex: Zona A, Zona B) dentro de um piso.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Secção adicionada com sucesso", content = @Content(schema = @Schema(implementation = SectionResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<SectionResponseDTO> addSection(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long floorId, @RequestBody CreateSectionDTO dto) {
        return new ResponseEntity<>(parkManagementService.addSectionToFloor(principal.getParkId(), floorId, dto), HttpStatus.CREATED);
    }

    @PatchMapping("/gestor/sections/{sectionId}")
    @Operation(summary = "Atualizar nome da secção", description = "Altera a designação/nome de uma secção existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Secção atualizada com sucesso", content = @Content(schema = @Schema(implementation = SectionResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<SectionResponseDTO> updateSection(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long sectionId, @RequestBody UpdateSectionDTO sectionDTO) {
        return ResponseEntity.ok(parkManagementService.updateSection(principal.getParkId(), sectionId, sectionDTO));
    }

    @DeleteMapping("/gestor/sections/{sectionId}")
    @Operation(summary = "Remover secção", description = "Elimina uma secção e os lugares a ela associados.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Secção removida com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> deleteSection(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long sectionId) {
=======
    @PostMapping("/gestor/floors/{floorId}/sections")
    public ResponseEntity<SectionResponseDTO> addSection(@AuthenticationPrincipal CustomUserDetails principal,
                                                          @PathVariable Long floorId,
                                                          @RequestBody CreateSectionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parkManagementService.addSectionToFloor(principal.getParkId(), floorId, dto));
    }

    @PatchMapping("/gestor/sections/{sectionId}")
    public ResponseEntity<SectionResponseDTO> updateSection(@AuthenticationPrincipal CustomUserDetails principal,
                                                             @PathVariable Long sectionId,
                                                             @RequestBody UpdateSectionDTO dto) {
        return ResponseEntity.ok(parkManagementService.updateSection(principal.getParkId(), sectionId, dto));
    }

    @DeleteMapping("/gestor/sections/{sectionId}")
    public ResponseEntity<Void> deleteSection(@AuthenticationPrincipal CustomUserDetails principal,
                                               @PathVariable Long sectionId) {
>>>>>>> origin/develop
        parkManagementService.deleteSection(principal.getParkId(), sectionId);
        return ResponseEntity.noContent().build();
    }

<<<<<<< HEAD
    //Gestão de Lugares
    @PostMapping("/gestor/sections/{sectionId}/spots")
    @Operation(summary = "Adicionar lugar a uma secção", description = "Cria um novo lugar de estacionamento físico dentro de uma secção.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Lugar criado com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = SpotResponseDTO.class)))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<List<SpotResponseDTO>> addSpot(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long sectionId, @RequestBody List<CreateParkingSpotDTO> dto) {
        return new ResponseEntity<>(parkManagementService.addSpotToSection(principal.getParkId(), sectionId, dto), HttpStatus.CREATED);
    }

    @DeleteMapping("/gestor/spots/{spotId}")
    @Operation(summary = "Remover lugar", description = "Elimina permanentemente um lugar de estacionamento do sistema.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Lugar removido com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Piso não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<Void> deleteSpot(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long spotId) {
        parkManagementService.deleteSpot(principal.getParkId(), spotId);
        return ResponseEntity.noContent().build();
    }
}
=======
    @PostMapping("/gestor/sections/{sectionId}/spots")
    public ResponseEntity<List<SpotResponseDTO>> addSpots(@AuthenticationPrincipal CustomUserDetails principal,
                                                           @PathVariable Long sectionId,
                                                           @RequestBody List<CreateParkingSpotDTO> dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parkManagementService.addSpotToSection(principal.getParkId(), sectionId, dto));
    }

    @DeleteMapping("/gestor/spots/{spotId}")
    public ResponseEntity<Void> deleteSpot(@AuthenticationPrincipal CustomUserDetails principal,
                                            @PathVariable Long spotId) {
        parkManagementService.deleteSpot(principal.getParkId(), spotId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/gestor/park/visibility")
    public ResponseEntity<VisibilityResponseDTO> updateVisibility(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody VisibilityRequestDTO request) {
        return ResponseEntity.ok(parkManagementService.updateVisibility(principal.getParkId(), request));
    }

    @PostMapping("/gestor/parks/authorized-clients")
    public ResponseEntity<Void> authorizeClient(@AuthenticationPrincipal CustomUserDetails principal,
                                                 @RequestParam String clientEmail) {
        parkManagementService.authorizeClient(principal.getParkId(), clientEmail);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/gestor/parks/authorized-clients/{clientId}")
    public ResponseEntity<Void> removeAuthorizedClient(@AuthenticationPrincipal CustomUserDetails principal,
                                                        @PathVariable Long clientId) {
        parkManagementService.removeAuthorizedClient(principal.getParkId(), clientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/gestor/parks/authorized-clients")
    public ResponseEntity<List<AuthorizedClientDTO>> getAuthorizedClients(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(parkManagementService.getAuthorizedClients(principal.getParkId()));
    }

    @GetMapping("/client/parks/access")
    public ResponseEntity<List<OccupancySummaryDTO>> getAccessibleParks(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(parkManagementService.getAccessibleParks(principal.getId()));
    }

    @DeleteMapping("/client/parks/{parkId}/access")
    public ResponseEntity<Void> removeClientAccess(@AuthenticationPrincipal CustomUserDetails principal,
                                                        @PathVariable Long parkId) {
        parkManagementService.removeAuthorizedClient(parkId, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
>>>>>>> origin/develop
