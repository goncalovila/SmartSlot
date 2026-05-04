package ua.ies.smartslot.service.analytics;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.DetailDashboardSummaryDTO;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SpotRepository;

@Service
public class DetailedDashboardService {

    private final OccupancyReadingRepository occupancyReadingRepository;
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;

    public DetailedDashboardService(OccupancyReadingRepository occupancyReadingRepository,
            ParkRepository parkRepository, SpotRepository spotRepository) {
        this.occupancyReadingRepository = occupancyReadingRepository;
        this.parkRepository = parkRepository;
        this.spotRepository = spotRepository;
    }

    public DetailDashboardSummaryDTO getDetailedDashboardSummary(long parkId) {
        parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        long totalVisits = occupancyReadingRepository.countOccupiedEventsByPark(parkId);
        long avgOccupancyTax = getAvgOccupancyTax(parkId);
        Duration avgStayDuration = getAvgStayDuration(parkId);

        return new DetailDashboardSummaryDTO(totalVisits, avgOccupancyTax, avgStayDuration);
    }

    private long getAvgOccupancyTax(Long parkId) {

        List<OccupancyEvent> events = occupancyReadingRepository.findEventsOrderByTime(parkId);

        if (events.isEmpty())
            return 0;

        Map<Long, Boolean> state = new HashMap<>();
        long totalWeighted = 0;
        long totalTime = 0;
        long occupiedCount = 0;

        Instant previousTime = events.getFirst().getTime();

        for (OccupancyEvent event : events) {
            Instant currentTime = event.getTime();

            long duration = Duration.between(previousTime, currentTime).getSeconds();

            totalWeighted += occupiedCount * duration;
            totalTime += duration;

            Long spotId = event.getParkingSpotId();
            Boolean newOccupied = event.getOccupied();
            Boolean previousOccupied = state.get(spotId);

            if (previousOccupied == null) {
                if (Boolean.TRUE.equals(newOccupied)) {
                    occupiedCount++;
                }
            } else if (!previousOccupied.equals(newOccupied)) {
                if (Boolean.TRUE.equals(newOccupied)) {
                    occupiedCount++;
                } else {
                    occupiedCount--;
                }
            }

            state.put(spotId, newOccupied);

            previousTime = currentTime;
        }

        // último segmento até agora
        Instant now = Instant.now();

        long duration = Duration.between(previousTime, now).getSeconds();

        totalWeighted += occupiedCount * duration;
        totalTime += duration;

        long totalSpots = spotRepository.countSpotsById(parkId);

        if (totalTime == 0 || totalSpots == 0)
            return 0;

        double avgOccupied = (double) totalWeighted / totalTime;
        double tax = (avgOccupied / totalSpots) * 100;

        return Math.round(tax);
    }

    private Duration getAvgStayDuration(Long parkId) {
        List<OccupancyEvent> events;

        events = occupancyReadingRepository.findEventsOrderByTime(parkId);

        Map<Long, Instant> openSessions = new HashMap<>();
        long totalSeconds = 0;
        long totalSessions = 0;

        for (OccupancyEvent event : events) {
            Long spotId = event.getParkingSpotId();

            if (Boolean.TRUE.equals(event.getOccupied())) {
                openSessions.put(spotId, event.getTime());
            } else {
                Instant entryTime = openSessions.get(spotId);

                if (entryTime != null) {
                    totalSeconds += Duration.between(entryTime, event.getTime()).getSeconds();
                    totalSessions++;
                    openSessions.remove(spotId);
                }
            }
        }

        if (totalSessions == 0) {
            return Duration.ZERO;
        }

        return Duration.ofSeconds(totalSeconds / totalSessions);
    }
}
