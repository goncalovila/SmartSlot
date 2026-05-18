package ua.ies.smartslot.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.CurrentOccupancyDTO;
import ua.ies.smartslot.dto.DetailDashboardSummaryDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyRecordsDTO;
import ua.ies.smartslot.dto.SendOccupancyHistoryDTO;
import ua.ies.smartslot.dto.SendPeakTimesDTO;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.OccupancyEvent;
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

    private LocalTime getPeakHourForDay(List<OccupancyEvent> events, DayOfWeek targetDay){
        ZoneId zoneId= ZoneId.of("Europe/Lisbon");

        Map<Integer, Integer> hourCounts = new HashMap<>();

        for (OccupancyEvent event : events){

            // ignorar eventos não ocupados
            if (!event.getOccupied()) {
                continue;
            }

            ZonedDateTime zdt = event.getTime().atZone(zoneId);

            // filtrar pelo dia da semana
            if (zdt.getDayOfWeek() != targetDay) {
                continue;
            }

            int hour = zdt.getHour();

            hourCounts.put(hour, hourCounts.getOrDefault(hour, 0) + 1);
        }

        // encontrar a hora com mais eventos
<<<<<<< HEAD
        int bestHour = 24;
=======
        int bestHour = -1;
>>>>>>> origin/develop
        int maxCount = -1;

        for (Map.Entry<Integer, Integer> entry : hourCounts.entrySet()){
            int hour = entry.getKey();
            int count = entry.getValue();

            if (count > maxCount || (count == maxCount && hour < bestHour)) {
                maxCount = count;
                bestHour = hour;
            }
        }

        return bestHour == -1 ? null : LocalTime.of(bestHour, 0);
    }
}
