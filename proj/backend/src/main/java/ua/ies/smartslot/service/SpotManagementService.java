package ua.ies.smartslot.service;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.exception.BusinessLogicException;
import ua.ies.smartslot.exception.NotImplementedException;
import ua.ies.smartslot.exception.ResourceNotFoundException;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.publisher.ParkingStructureEventPublisher;
import ua.ies.smartslot.repository.SpotRepository;

@Service
@AllArgsConstructor
public class SpotManagementService {
    private final SpotRepository spotRepository;
    private final ParkingStructureEventPublisher parkingStructureEventPublisher;

    private ParkingSpot getParkingSpotBySpotId(Long spotId) {
        return spotRepository.findById(spotId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking spot not found for id: " + spotId));
    }

    public void updateSpotStateById(Long spotId, SpotState state, Long managerId) {
        ParkingSpot spot = getParkingSpotBySpotId(spotId);

        if(managerId != spotRepository.findManagerIdById(spotId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Spot does not belong to your park");
        }

        if (spot.getState() == state) {
            return;
        }

        // Cannot change spot to BOOKED state if it's not bookable
        if (!spot.isBookable() && state == SpotState.BOOKED) {
            throw new BusinessLogicException("Parking spot is not bookable");
        }

        if (state == SpotState.INACTIVE) {
            spot.setLicensePlate(null);
            spot.setOccupied(false);
        }
        spot.setState(state);
        spotRepository.save(spot);
        parkingStructureEventPublisher.publishStructureChanged(spot.getSection().getFloor().getPark().getId());
    }

    public void updateSpotTypeById(Long spotId, SpotType type, Long managerId) {
        ParkingSpot spot = getParkingSpotBySpotId(spotId);

        if(managerId != spotRepository.findManagerIdById(spotId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Spot does not belong to your park");
        }

        if (spot.getType() == type) {
            return;
        }

        spot.setType(type);
        spotRepository.save(spot);
    }

    public void updateBookableSpotById(Long spotId, boolean bookable, Long managerId) {
        ParkingSpot spot = getParkingSpotBySpotId(spotId);

        if(managerId != spotRepository.findManagerIdById(spotId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Spot does not belong to your park");
        }

        if (spot.isBookable() == bookable) {
            return;
        }

        // We can set a BOOKED(state) spot to not bookable, since it will only prevent
        // future bookings
        spot.setBookable(bookable);
        spotRepository.save(spot);
    }

    /*
     * We need a bookings entity to correctly book a spot.
     * A spot can be booked until Friday, so allow it to be booked to any date after
     * that
     */
    public void bookSpotById(Long spotId, String licensePlate) {
        throw new NotImplementedException(
                "Booking parking spots is not implemented yet");
    }
}
