package ua.ies.smartslot.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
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
public class OccupancyController {
    private final OccupancyService occupancyService;
    private final ParkManagementService parkManagementService;

<<<<<<< HEAD
    @GetMapping("/parks")
    public ResponseEntity<List<OccupancySummaryDTO>> getAllParks(@RequestParam(required = false) SpotType type) {
        return new ResponseEntity<>(occupancyService.getAllParksOccupancySimple(type), HttpStatus.OK);
=======
    @GetMapping("/parks/public")
    public ResponseEntity<List<OccupancySummaryDTO>> getAllPublicParks(@RequestParam(required = false) SpotType type) {
        return new ResponseEntity<>(occupancyService.getAllPublicParksOccupancySimple(type), HttpStatus.OK);
>>>>>>> origin/develop
    }

    @GetMapping("/parks/{id}/dashboard")
    public ResponseEntity<OccupancyDashboardDTO> getParkSimplifiedDashboardByParkId(@PathVariable Long id){
        return new ResponseEntity<>(occupancyService.getParkOccupancyByIdSimple(id), HttpStatus.OK);
    }

    @GetMapping("/gestor/dashboard")
    public ResponseEntity<OccupancyDashboardDTO> getParkDetailedDashboardByGestorId(
            @AuthenticationPrincipal CustomUserDetails principal) {

        Park park = parkManagementService.getParkByManagerId(principal.getId());
        return new ResponseEntity<>(
                occupancyService.getParkOccupancyByIdDetailed(park.getId()), HttpStatus.OK);
    }

    @GetMapping("/gestor/floors")
    public ResponseEntity<List<FloorSelectDTO>> getParkFloors(
            @AuthenticationPrincipal CustomUserDetails principal) {

        Park park = parkManagementService.getParkByManagerId(principal.getId());
        return new ResponseEntity<>(
                parkManagementService.getParkFloors(park.getId()), HttpStatus.OK);
    }

    @GetMapping("/gestor/floor/{floorId}")
    public ResponseEntity<List<SpotDetailsDTO>> getParkFloorDetails(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long floorId) {

        Park park = parkManagementService.getParkByManagerId(principal.getId());

        return new ResponseEntity<>(
                parkManagementService.getParkFloorSpotsDetailsForManager(floorId, park.getId()), HttpStatus.OK);
    }


}
