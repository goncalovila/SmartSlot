package ua.ies.smartslot.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.SpotManagementService;

@AllArgsConstructor
@RestController
@RequestMapping("/gestor")
@SecurityRequirement(name = "bearerAuth")
public class SpotController {
    private final SpotManagementService spotManagementService;

    @PatchMapping("/spot/{id}/state")
    public ResponseEntity<Void> updateSpotStateById(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable(name = "id") Long spotId,
            @RequestParam(name = "state")SpotState state) {

        Long managerId = principal.getId();

        spotManagementService.updateSpotStateById(spotId, state, managerId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/spot/{id}/type")
    public ResponseEntity<Void> updateSpotTypeById(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable(name = "id") Long spotId,
            @RequestParam(name = "type") SpotType type) {

        Long managerId = principal.getId();

        spotManagementService.updateSpotTypeById(spotId, type, managerId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/spot/{id}/bookable")
    public ResponseEntity<Void> updateBookableById(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable(name = "id") Long spotId,
            @RequestParam(name = "bookable")  boolean bookable) {

        Long managerId = principal.getId();

        spotManagementService.updateBookableSpotById(spotId, bookable, managerId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
