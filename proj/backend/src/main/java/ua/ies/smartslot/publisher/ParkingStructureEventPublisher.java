package ua.ies.smartslot.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import ua.ies.smartslot.config.RabbitMQConfig;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ParkingStructureEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishStructureChanged() {
        ParkingStructureChangedEvent event = new ParkingStructureChangedEvent(
                "PARKING_STRUCTURE_CHANGED",
                null,
                true,
                Instant.now().toString()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PARKING_CONFIG_EXCHANGE,
                RabbitMQConfig.PARKING_STRUCTURE_ROUTING_KEY,
                event
        );
    }

    public void publishStructureChanged(Long parkId) {
        ParkingStructureChangedEvent event = new ParkingStructureChangedEvent(
                "PARKING_STRUCTURE_CHANGED",
                parkId,
                false,
                Instant.now().toString()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PARKING_CONFIG_EXCHANGE,
                RabbitMQConfig.PARKING_STRUCTURE_ROUTING_KEY,
                event
        );
    }

    public record ParkingStructureChangedEvent(
            String type,
            Long parkId,
            boolean requiresFullRefresh,
            String timestamp
    ) {}
}