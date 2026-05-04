package ua.ies.smartslot.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CurrentOccupancyDTO {
    private long occupiedSpots;
    private Instant timestamp;
}