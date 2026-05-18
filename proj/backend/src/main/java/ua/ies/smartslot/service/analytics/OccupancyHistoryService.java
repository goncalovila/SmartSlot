package ua.ies.smartslot.service.analytics;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.CurrentOccupancyDTO;
import ua.ies.smartslot.dto.OccupancyHistoryPointDTO;
import ua.ies.smartslot.dto.SendOccupancyHistoryDTO;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SpotRepository;

@Service
public class OccupancyHistoryService {

    private final OccupancyReadingRepository occupancyReadingRepository;
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;

    public OccupancyHistoryService(OccupancyReadingRepository occupancyReadingRepository,
                                   ParkRepository parkRepository, SpotRepository spotRepository) {
        this.occupancyReadingRepository = occupancyReadingRepository;
        this.parkRepository = parkRepository;
        this.spotRepository = spotRepository;
    }

    public SendOccupancyHistoryDTO getOccupancyHistory(long parkId, SpotType type, LocalDate startDate,
                                                       LocalDate endDate, Boolean live) {

        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        boolean isLive = Boolean.TRUE.equals(live);

        if (startDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate é obrigatório");
        }

        ZoneId zoneId = ZoneId.of("Europe/Lisbon");
        LocalDate today = LocalDate.now(zoneId);
        LocalDate effectiveEndDate = (endDate != null) ? endDate : today;

        if (startDate.isAfter(effectiveEndDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "startDate não pode ser posterior a endDate");
        }

        long days = ChronoUnit.DAYS.between(startDate, effectiveEndDate) + 1;

        if (isLive && (days != 1 || !startDate.isEqual(today) || !effectiveEndDate.isEqual(today) || type != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "live=true só é permitido para pedidos de um único dia e apenas para o dia atual");
        }

        long totalSpots = getTotalSpots(parkId, type);

        List<OccupancyHistoryPointDTO> points;

        if (days == 1) {
            points = buildOneDayPoints(parkId, type, startDate, park.getOpenTime(), park.getClosureTime(), zoneId);
        } else if (days <= 7) {
            points = buildWeekPoints(parkId, type, startDate, effectiveEndDate, park.getOpenTime(),
                    park.getClosureTime(), zoneId);
        } else {
            points = buildMonthPoints(parkId, type, startDate, effectiveEndDate, park.getOpenTime(),
                    park.getClosureTime(), zoneId);
        }

<<<<<<< HEAD
        return new SendOccupancyHistoryDTO(type, totalSpots, points, isLive);
=======
        return new SendOccupancyHistoryDTO(type, totalSpots, points, isLive, park.getOpenTime(), park.getClosureTime());
>>>>>>> origin/develop
    }

    /**
     * Calculates the effective end datetime for a given date.
     * If the date is today, returns the earlier of now or closingTime.
     * Otherwise, returns the closingTime for that date.
     */
    private LocalDateTime calculateEffectiveEnd(LocalDate date, LocalTime closingTime, ZoneId zoneId) {
        LocalDateTime closingDateTime = LocalDateTime.of(date, closingTime);
        if (date.isEqual(LocalDate.now(zoneId))) {
            LocalDateTime now = LocalDateTime.now(zoneId);
            return now.isBefore(closingDateTime) ? now : closingDateTime;
        }
        return closingDateTime;
    }

    private List<OccupancyHistoryPointDTO> buildOneDayPoints(Long parkId, SpotType type, LocalDate date,
                                                             LocalTime openingTime, LocalTime closingTime, ZoneId zoneId) {
        LocalDateTime start = LocalDateTime.of(date, openingTime);
        LocalDateTime end = calculateEffectiveEnd(date, closingTime, zoneId);

        if (end.isBefore(start)) {
            return Collections.emptyList();
        }

        List<Instant> instants = buildInstants(start, end, zoneId, Duration.ofHours(1));

        if (instants.isEmpty()) {
            return Collections.emptyList();
        }

        List<OccupancyEvent> events = fetchEventsUntil(parkId, type, instants.getLast());

        return calculatePointsAtInstants(events, instants);
    }

    private List<OccupancyHistoryPointDTO> buildWeekPoints(Long parkId, SpotType type, LocalDate startDate,
                                                           LocalDate endDate, LocalTime openingTime, LocalTime closingTime, ZoneId zoneId) {
        List<OccupancyHistoryPointDTO> points = new ArrayList<>();

        LocalDateTime globalEnd = calculateEffectiveEnd(endDate, closingTime, zoneId);
        List<OccupancyEvent> events = fetchEventsUntil(parkId, type, globalEnd.atZone(zoneId).toInstant());

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = LocalDateTime.of(date, openingTime);
            LocalDateTime dayEnd = calculateEffectiveEnd(date, closingTime, zoneId);

            if (dayEnd.isBefore(dayStart)) {
                continue;
            }

            long totalMinutes = Duration.between(dayStart, dayEnd).toMinutes();
            if (totalMinutes <= 0) {
                continue;
            }

            LocalDateTime middle = dayStart.plusMinutes(totalMinutes / 2);

            long firstHalfAverage = calculateTimeWeightedAverage(
                events,
                dayStart.atZone(zoneId).toInstant(),
                middle.atZone(zoneId).toInstant()
            );

            long secondHalfAverage = calculateTimeWeightedAverage(
                events,
                middle.atZone(zoneId).toInstant(),
                dayEnd.atZone(zoneId).toInstant()
            );

            LocalDateTime firstHalfMiddle = dayStart.plusMinutes(totalMinutes / 4);
            LocalDateTime secondHalfMiddle = middle.plusMinutes(totalMinutes / 4);

            points.add(new OccupancyHistoryPointDTO(firstHalfMiddle.atZone(zoneId).toInstant(), firstHalfAverage));
            points.add(new OccupancyHistoryPointDTO(secondHalfMiddle.atZone(zoneId).toInstant(), secondHalfAverage));
        }

        return points;
    }

    private List<OccupancyHistoryPointDTO> buildMonthPoints(Long parkId, SpotType type, LocalDate startDate,
                                                            LocalDate endDate, LocalTime openingTime, LocalTime closingTime, ZoneId zoneId) {
        List<OccupancyHistoryPointDTO> points = new ArrayList<>();

        LocalDateTime globalEnd = calculateEffectiveEnd(endDate, closingTime, zoneId);
        List<OccupancyEvent> events = fetchEventsUntil(parkId, type, globalEnd.atZone(zoneId).toInstant());

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = LocalDateTime.of(date, openingTime);
            LocalDateTime dayEnd = calculateEffectiveEnd(date, closingTime, zoneId);

            if (dayEnd.isBefore(dayStart)) {
                continue;
            }

            List<Instant> instants = buildInstants(dayStart, dayEnd, zoneId, Duration.ofHours(2));
            if (instants.isEmpty()) {
                continue;
            }

            long totalMinutes = Duration.between(dayStart, dayEnd).toMinutes();
            if (totalMinutes <= 0) {
                continue;
            }

            long dailyAverage = calculateTimeWeightedAverage(
                events,
                dayStart.atZone(zoneId).toInstant(),
                dayEnd.atZone(zoneId).toInstant()
            );

            LocalDateTime middleDay = dayStart.plusMinutes(totalMinutes / 2);

            points.add(new OccupancyHistoryPointDTO(middleDay.atZone(zoneId).toInstant(), dailyAverage));
        }

        return points;
    }

    private List<OccupancyEvent> fetchEventsUntil(Long parkId, SpotType type, Instant endInstant) {
        if (type == null) {
            return occupancyReadingRepository.findEventsUntilInstantByPark(parkId, endInstant);
        }
<<<<<<< HEAD
        return occupancyReadingRepository.findEventsUntilInstantByParkAndType(parkId, type, endInstant);
=======
        return occupancyReadingRepository.findEventsUntilInstantByParkAndType(parkId, type.name(), endInstant);
>>>>>>> origin/develop
    }

    private List<Instant> buildInstants(LocalDateTime start, LocalDateTime end, ZoneId zoneId, Duration step) {
        List<Instant> instants = new ArrayList<>();
        LocalDateTime current = start;

        while (!current.isAfter(end)) {
            instants.add(current.atZone(zoneId).toInstant());
            current = current.plus(step);
        }

        return instants;
    }

    private List<OccupancyHistoryPointDTO> calculatePointsAtInstants(List<OccupancyEvent> events,
                                                                     List<Instant> instants) {
        List<OccupancyHistoryPointDTO> points = new ArrayList<>();

        for (Instant instant : instants) {
            long occupied = calculateOccupiedAtInstant(events, instant);
            points.add(new OccupancyHistoryPointDTO(instant, occupied));
        }

        return points;
    }

    private long calculateTimeWeightedAverage(
            List<OccupancyEvent> events,
            Instant start,
            Instant end
    ) {
        if (!end.isAfter(start)) {
            return 0;
        }

        Map<Long, Boolean> stateBySpot = new HashMap<>();

        for (OccupancyEvent event : events) {
            if (!event.getTime().isBefore(start)) {
                break;
            }
            stateBySpot.put(event.getParkingSpotId(), event.getOccupied());
        }

        long occupied = countOccupied(stateBySpot);
        Instant previous = start;
        long weightedSumSeconds = 0;

        for (OccupancyEvent event : events) {
            Instant eventTime = event.getTime();

            if (eventTime.isBefore(start)) {
                continue;
            }

            if (!eventTime.isBefore(end)) {
                break;
            }

            long seconds = Duration.between(previous, eventTime).getSeconds();
            weightedSumSeconds += occupied * seconds;

            stateBySpot.put(event.getParkingSpotId(), event.getOccupied());
            occupied = countOccupied(stateBySpot);

            previous = eventTime;
        }

        long remainingSeconds = Duration.between(previous, end).getSeconds();
        weightedSumSeconds += occupied * remainingSeconds;

        long totalSeconds = Duration.between(start, end).getSeconds();

       return Math.round((double) weightedSumSeconds / totalSeconds);
    }

    private long calculateOccupiedAtInstant(List<OccupancyEvent> events, Instant instant) {
        Map<Long, Boolean> lastStateBySpot = new HashMap<>();

        for (OccupancyEvent event : events) {
            if (event.getTime().isAfter(instant)) {
                break;
            }
            lastStateBySpot.put(event.getParkingSpotId(), event.getOccupied());
        }

        return countOccupied(lastStateBySpot);
    }

    public CurrentOccupancyDTO getCurrentOccupancy(Long parkId) {
        parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

<<<<<<< HEAD
        long occupiedSpots = spotRepository.countOccupiedSpotsById(parkId);
=======
        long occupiedSpots = spotRepository.countOccupiedByParkId(parkId);
>>>>>>> origin/develop

        return new CurrentOccupancyDTO(occupiedSpots, Instant.now());
    }

    private long countOccupied(Map<Long, Boolean> stateBySpot) {
        return stateBySpot.values().stream()
                .filter(Boolean.TRUE::equals)
                .count();
    }

    private long getTotalSpots(Long parkId, SpotType type) {
        if (type == null) {
            return spotRepository.countSpotsById(parkId);
        }
        return spotRepository.countSpotsByIdAndType(parkId, type);
    }
}