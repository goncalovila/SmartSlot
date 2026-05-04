package ua.ies.smartslot.service.analytics;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.MaxOccupancyRecordDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyRecordsDTO;
import ua.ies.smartslot.dto.SpotCountDTO;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SpotRepository;

@Service
public class MaxOccupancyService {

    private final OccupancyReadingRepository occupancyReadingRepository;
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;

    public MaxOccupancyService(OccupancyReadingRepository occupancyReadingRepository, ParkRepository parkRepository,
            SpotRepository spotRepository) {
        this.occupancyReadingRepository = occupancyReadingRepository;
        this.parkRepository = parkRepository;
        this.spotRepository = spotRepository;
    }

    public SendMaxOccupancyDTO getMaxOccupancy(Long parkId) {
        parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<OccupancyEvent> events = occupancyReadingRepository.findEventsOrderByTime(parkId);

        Map<String, Integer> maxOccupancy = new HashMap<>();

        long totalSpots = spotRepository.countSpotsById(parkId);

        List<SpotCountDTO> spotsByType = spotRepository.countSpotsByType(parkId);

        Map<Long, SpotType> spotTypeById = buildSpotTypeMap(parkId);

        maxOccupancy.put("TOTAL", getMaxOccupancyMoments(events, null, totalSpots, spotTypeById).size());

        for (SpotCountDTO NumSpot : spotsByType) {
            maxOccupancy.put(NumSpot.type().name(),
                    getMaxOccupancyMoments(events, NumSpot.type(), NumSpot.count(), spotTypeById).size());
        }

        return new SendMaxOccupancyDTO(maxOccupancy);
    }

    private Map<Long, SpotType> buildSpotTypeMap(Long parkId) {
        List<ParkingSpot> spots = spotRepository.findBySectionFloorParkId(parkId);

        Map<Long, SpotType> spotTypeById = new HashMap<>();

        for (ParkingSpot spot : spots) {
            spotTypeById.put(spot.getId(), spot.getType());
        }

        return spotTypeById;
    }

    public SendMaxOccupancyRecordsDTO getMaxOccupancyRecords(Long parkId, SpotType type) {
        parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<OccupancyEvent> events = occupancyReadingRepository.findEventsOrderByTime(parkId);

        long totalSpots;

        if (type != null) {
            totalSpots = spotRepository.countSpotsByIdAndType(parkId, type);
        } else {
            totalSpots = spotRepository.countSpotsById(parkId);
        }

        Map<Long, SpotType> spotTypeById = buildSpotTypeMap(parkId);

        List<MaxOccupancyRecordDTO> records = getMaxOccupancyMoments(events, type, totalSpots, spotTypeById);

        return new SendMaxOccupancyRecordsDTO(records);
    }

    private List<MaxOccupancyRecordDTO> getMaxOccupancyMoments(List<OccupancyEvent> events, SpotType type,
            Long totalSpots, Map<Long, SpotType> spotTypeById) {

        List<MaxOccupancyRecordDTO> result = new ArrayList<>();

        if (events.isEmpty()) {
            return result;
        }

        List<OccupancyEvent> filteredEvents = new ArrayList<>();
        for (OccupancyEvent event : events) {
            if (type != null) {
                SpotType spotType = spotTypeById.get(event.getParkingSpotId());

                if (spotType != type) {
                    continue;
                }
            }

            filteredEvents.add(event);
        }

        int currentOccupancy = 0;
        boolean wasFull = false;

        for (OccupancyEvent event : filteredEvents) {
            if (Boolean.TRUE.equals(event.getOccupied())) {
                currentOccupancy++;
            } else {
                currentOccupancy--;
            }

            if (currentOccupancy < 0) {
                currentOccupancy = 0;
            }
            if (currentOccupancy > totalSpots.intValue()) {
                currentOccupancy = totalSpots.intValue();
            }

            boolean isFull = currentOccupancy == totalSpots.intValue();

            if (isFull && !wasFull) {
                LocalDate date = event.getTime()
                        .atZone(ZoneId.of("Europe/Lisbon"))
                        .toLocalDate();

                LocalTime hour = event.getTime()
                        .atZone(ZoneId.of("Europe/Lisbon"))
                        .toLocalTime();

                result.add(new MaxOccupancyRecordDTO(date, hour));
            }

            wasFull = isFull;
        }

        return result;
    }
}
