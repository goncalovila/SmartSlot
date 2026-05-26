package ua.ies.smartslot.service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import ua.ies.smartslot.dto.CurrentOccupancyDTO;
import ua.ies.smartslot.dto.DetailDashboardSummaryDTO;
import ua.ies.smartslot.dto.ParkSpotsTypeAvailablesDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyRecordsDTO;
import ua.ies.smartslot.dto.SendOccupancyHistoryDTO;
import ua.ies.smartslot.dto.SendPeakTimesDTO;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.service.analytics.DetailedDashboardService;
import ua.ies.smartslot.service.analytics.MaxOccupancyService;
import ua.ies.smartslot.service.analytics.OccupancyHistoryService;

@Service
public class AnalyticsService {
    
    private final OccupancyReadingRepository occupancyReadingRepository;
    private final ParkRepository parkRepository;

    private final MaxOccupancyService maxOccupancyService;
    private final OccupancyHistoryService occupancyHistoryService;
    private final DetailedDashboardService detailedDashboardService;

    public AnalyticsService(OccupancyReadingRepository occupancyReadingRepository, ParkRepository parkRepository, OccupancyHistoryService occupancyHistoryService, DetailedDashboardService detailedDashboardService, MaxOccupancyService maxOccupancyService){
        this.occupancyReadingRepository= occupancyReadingRepository;
        this.parkRepository= parkRepository;

        this.occupancyHistoryService= occupancyHistoryService;
        this.detailedDashboardService= detailedDashboardService;
        this.maxOccupancyService = maxOccupancyService;
    }


    public SendOccupancyHistoryDTO getOccupancyHistory(long parkId, SpotType type, LocalDate startDate, LocalDate endDate, Boolean live){
        return occupancyHistoryService.getOccupancyHistory(parkId, type, startDate, endDate, live);
    }

    public CurrentOccupancyDTO getCurrentOccupancy(Long parkId){
        return occupancyHistoryService.getCurrentOccupancy(parkId);
    }

    public DetailDashboardSummaryDTO getDetailedDashboardSummary(Long parkId){
        return detailedDashboardService.getDetailedDashboardSummary(parkId);
    }

    public SendMaxOccupancyDTO getMaxOccupancy(Long parkId){
        return maxOccupancyService.getMaxOccupancy(parkId);
    }

    public SendMaxOccupancyRecordsDTO getMaxOccupancyRecords(Long parkId, SpotType type){
        return maxOccupancyService.getMaxOccupancyRecords(parkId, type);
    }

    public ParkSpotsTypeAvailablesDTO getAvailableSpots(Long parkId) {
        Park park = parkRepository.findById(parkId)
            .orElseThrow(() -> new EntityNotFoundException("Parque não encontrado."));

        Set<SpotType> availableTypes = park.getFloors().stream()
            .flatMap(floor -> floor.getSections().stream())
            .flatMap(section -> section.getSpots().stream())
            .map(ParkingSpot::getType)
            .collect(Collectors.toCollection(LinkedHashSet::new));

        return new ParkSpotsTypeAvailablesDTO(
            new ArrayList<>(availableTypes)
        );
    }

    public SendPeakTimesDTO getPeakTimes(long parkId){
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<OccupancyEvent> events = occupancyReadingRepository.findEventsOrderByTime(parkId);

        Map<DayOfWeek, LocalTime> peakTimes= new HashMap<>();

        for (DayOfWeek day : DayOfWeek.values()) {
            peakTimes.put(day, getPeakHourForDay(events, day));
        }    
        return new SendPeakTimesDTO(peakTimes);
    }

    private LocalTime getPeakHourForDay(List<OccupancyEvent> events, DayOfWeek targetDay) {
        ZoneId zoneId = ZoneId.of("Europe/Lisbon");

        // Guarda os lugares atualmente ocupados
        Set<Long> occupiedSpots = new HashSet<>();

        // Para cada hora, guarda a soma de minutos ocupados
        Map<Integer, Long> occupiedMinutesByHour = new HashMap<>();

        for (int i = 0; i < events.size(); i++) {
            OccupancyEvent currentEvent = events.get(i);

            Long spotId = currentEvent.getParkingSpotId();

            ZonedDateTime currentTime = currentEvent.getTime().atZone(zoneId);

            // Atualizar o estado do lugar
            if (currentEvent.getOccupied()) {
                occupiedSpots.add(spotId);
            } else {
                occupiedSpots.remove(spotId);
            }

            // Se não houver próximo evento, não sabemos até quando este estado durou
            if (i + 1 >= events.size()) {
                continue;
            }

            OccupancyEvent nextEvent = events.get(i + 1);
            ZonedDateTime nextTime = nextEvent.getTime().atZone(zoneId);

            // Adicionar a ocupação atual ao intervalo entre currentTime e nextTime
            addOccupiedMinutes(
                occupiedMinutesByHour,
                currentTime,
                nextTime,
                occupiedSpots.size(),
                targetDay
            );
        }

        int bestHour = -1;
        long maxOccupiedMinutes = -1;

        for (Map.Entry<Integer, Long> entry : occupiedMinutesByHour.entrySet()) {
            int hour = entry.getKey();
            long occupiedMinutes = entry.getValue();

            if (occupiedMinutes > maxOccupiedMinutes ||
                (occupiedMinutes == maxOccupiedMinutes && hour < bestHour)) {
                maxOccupiedMinutes = occupiedMinutes;
                bestHour = hour;
            }
        }

        return bestHour == -1 ? null : LocalTime.of(bestHour, 0);
    }

    private void addOccupiedMinutes(
        Map<Integer, Long> occupiedMinutesByHour,
        ZonedDateTime start,
        ZonedDateTime end,
        int occupiedCount,
        DayOfWeek targetDay
    ) {
        if (!start.isBefore(end) || occupiedCount == 0) {
            return;
        }

        ZonedDateTime cursor = start;

        while (cursor.isBefore(end)) {
            ZonedDateTime nextHour = cursor
                .truncatedTo(ChronoUnit.HOURS)
                .plusHours(1);

            ZonedDateTime intervalEnd = nextHour.isBefore(end) ? nextHour : end;

            if (cursor.getDayOfWeek() == targetDay) {
                int hour = cursor.getHour();

                long minutes = Duration.between(cursor, intervalEnd).toMinutes();

                long occupiedMinutes = minutes * occupiedCount;

                occupiedMinutesByHour.put(
                    hour,
                    occupiedMinutesByHour.getOrDefault(hour, 0L) + occupiedMinutes
                );
            }

            cursor = intervalEnd;
        }
    }
}
