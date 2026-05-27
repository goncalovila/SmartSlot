package ua.ies.smartslot.controller;


import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import ua.ies.smartslot.dto.*;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.ParkManagementService;
import java.util.List;


@AllArgsConstructor
@RestController
@SecurityRequirement(name = "bearerAuth")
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
        parkManagementService.deletePark(principal.getParkId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/admin/parks/{parkId}")
    public ResponseEntity<Void> deleteParkAsAdmin(@PathVariable Long parkId) {
        parkManagementService.deletePark(parkId);
        return ResponseEntity.noContent().build();
    }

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
        parkManagementService.deleteFloor(principal.getParkId(), floorId);
        return ResponseEntity.noContent().build();
    }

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
        parkManagementService.deleteSection(principal.getParkId(), sectionId);
        return ResponseEntity.noContent().build();
    }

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
    public ResponseEntity<List<OccupancySummaryDTO>> getAccessibleParks(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) SpotType type) {
        return ResponseEntity.ok(parkManagementService.getAccessibleParks(principal.getId(), type));
    }

    @DeleteMapping("/client/parks/{parkId}/access")
    public ResponseEntity<Void> removeClientAccess(@AuthenticationPrincipal CustomUserDetails principal,
                                                        @PathVariable Long parkId) {
        parkManagementService.removeAuthorizedClient(parkId, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
