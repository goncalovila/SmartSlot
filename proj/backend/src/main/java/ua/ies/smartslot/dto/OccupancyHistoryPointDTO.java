package ua.ies.smartslot.dto;

import java.time.Instant;

public record OccupancyHistoryPointDTO(Instant time, long occupiedSpots) {

}
