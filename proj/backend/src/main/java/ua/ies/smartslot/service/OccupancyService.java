package ua.ies.smartslot.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ua.ies.smartslot.dto.OccupancyDashboardDTO;
import ua.ies.smartslot.dto.OccupancyDashboardDTO.SpotTypeStats;
import ua.ies.smartslot.dto.OccupancySummaryDTO;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.enums.Visibility;
import ua.ies.smartslot.exception.ResourceNotFoundException;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SpotRepository;

import java.util.List;

@AllArgsConstructor
@Service
public class OccupancyService {
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;

    /*
     * CLIENT-FACING DASHBOARD: Shows occupancy stats with ACTIVE spots
     * OCCUPIED/ACTIVE SLOTS
     */
    public List<OccupancySummaryDTO> getAllPublicParksOccupancySimple(SpotType type) {
        return parkRepository.findAll().stream()
                // map each Park in the stream to a corresponding ParkSummaryDTO
                .filter(park -> park.getVisibility() == Visibility.PUBLIC)
                .map(park -> {
                    OccupancySummaryDTO dto = new OccupancySummaryDTO();

                    dto.setId(park.getId());
                    dto.setName(park.getName());
                    dto.setAddress(park.getAddress());

                    if (type == null) {
                        // if no type was specified, count all active slots (occupied or not)
                        dto.setActiveCount(spotRepository.countByParkIdAndState(park.getId(), SpotState.ACTIVE));
                        dto.setOccupiedCount(spotRepository.countOccupiedByParkId(park.getId()));
                    } else {
                        // else, count active slots of type
                        dto.setActiveCount(
                                spotRepository.countByParkIdAndTypeAndState(park.getId(), type, SpotState.ACTIVE));
                        dto.setOccupiedCount(spotRepository.countOccupiedByParkIdAndType(park.getId(), type));
                    }

                    return dto;
                    // this makes so parks with zero spots of that type aren't displayed
                }).filter(dto -> dto.getActiveCount() > 0).toList();
    }

    public OccupancyDashboardDTO getParkOccupancyByIdSimple(Long id) {
        return parkRepository.findById(id).map(park -> {
            OccupancyDashboardDTO dto = new OccupancyDashboardDTO();

            dto.setId(park.getId());
            dto.setName(park.getName());
            dto.setAddress(park.getAddress());

            dto.setStandard(new SpotTypeStats(
                    // active slots (active slots represent slots that aren't booked and can be used
                    // for general parking)
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.STANDARD, SpotState.ACTIVE),
                    // occupied
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.STANDARD)));

            dto.setElectric(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.ELECTRIC, SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.ELECTRIC)));
            dto.setReducedMobility(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.REDUCED_MOBILITY,
                            SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.REDUCED_MOBILITY)));
            dto.setMoto(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.MOTO, SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.MOTO)));

            return dto;

        }).orElseThrow(() -> new ResourceNotFoundException("Park with id " + id + " not found"));
    }

    /*
     * MANAGER-FACING DASHBOARD: Shows occupancy stats for ACTIVE spots per type,
     * plus a dedicated BOOKED card and inactive counts per type.
     */
    public OccupancyDashboardDTO getParkOccupancyByIdDetailed(Long id) {
        return parkRepository.findById(id).map(park -> {
            OccupancyDashboardDTO dto = new OccupancyDashboardDTO();

            dto.setId(park.getId());
            dto.setName(park.getName());
            dto.setAddress(park.getAddress());

            dto.setStandard(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.STANDARD, SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.STANDARD),
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.STANDARD, SpotState.INACTIVE)));

            dto.setElectric(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.ELECTRIC, SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.ELECTRIC),
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.ELECTRIC, SpotState.INACTIVE)));

            dto.setReducedMobility(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.REDUCED_MOBILITY, SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.REDUCED_MOBILITY),
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.REDUCED_MOBILITY, SpotState.INACTIVE)));

            dto.setMoto(new SpotTypeStats(
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.MOTO, SpotState.ACTIVE),
                    spotRepository.countOccupiedByParkIdAndType(park.getId(), SpotType.MOTO),
                    spotRepository.countByParkIdAndTypeAndState(park.getId(), SpotType.MOTO, SpotState.INACTIVE)));

            dto.setBooked(new SpotTypeStats(
                    spotRepository.countByParkIdAndState(park.getId(), SpotState.BOOKED),
                    spotRepository.countOccupiedByParkIdAndState(park.getId(), SpotState.BOOKED)));

            return dto;

        }).orElseThrow(() -> new ResourceNotFoundException("Park with id " + id + " not found"));
    }
}
