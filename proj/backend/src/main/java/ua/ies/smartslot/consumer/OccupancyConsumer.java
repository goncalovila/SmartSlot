package ua.ies.smartslot.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ua.ies.smartslot.config.RabbitMQConfig;
import ua.ies.smartslot.dto.OccupancyDashboardDTO;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.SpotRepository;
import ua.ies.smartslot.service.AbuseDetectionService;
import ua.ies.smartslot.service.OccupancyService;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class OccupancyConsumer {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private final SpotRepository spotRepository;
    private final OccupancyReadingRepository occupancyReadingRepository;
    private final OccupancyService occupancyService;
    private final AbuseDetectionService abuseDetectionService;

    @RabbitListener(queues = RabbitMQConfig.OCCUPANCY_QUEUE)
    @Transactional
    public void consume(SensorEvent event) {
        ParkingSpot spot = spotRepository.findById(event.spotId()).orElse(null);
        if (spot == null) {
            log.warn("Ignoring sensor event for unknown spot ID: {}", event.spotId());
            return;
        }

        spot.setOccupied(event.occupied());
        spot.setLicensePlate(event.licensePlate());
        spotRepository.save(spot);

        OccupancyEvent record = new OccupancyEvent();
        record.setParkingSpotId(spot.getId());
        record.setOccupied(event.occupied());
        record.setTime(Instant.now());
        occupancyReadingRepository.save(record);

        abuseDetectionService.detectAbuseFromSensorEvent(
                spot.getId(),
                event.occupied(),
                event.licensePlate());

        Long parkId = spot.getSection().getFloor().getPark().getId();

        OccupancyDashboardDTO dto = occupancyService.getParkOccupancyByIdDetailed(parkId);

        // Manager topic: full data including booked spots
        simpMessagingTemplate.convertAndSend("/topic/occupancy/manager/" + parkId, dto);
        log.debug("[WS] sent manager update for park {}", parkId);

        // Client topic: strip booked info regardless of visibility
        // (private-park clients are already authorization-gated at the REST level)
        dto.setBooked(null);
        simpMessagingTemplate.convertAndSend("/topic/occupancy/" + parkId, dto);
        log.debug("[WS] sent client update for park {}", parkId);
    }

    public record SensorEvent(Long spotId, boolean occupied, String licensePlate) {}
}
