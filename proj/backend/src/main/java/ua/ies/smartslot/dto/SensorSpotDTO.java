package ua.ies.smartslot.dto;

import java.time.LocalTime;

public record SensorSpotDTO(
        Long spotId,
        Long parkId,
        LocalTime openTime,
        LocalTime closureTime,
        boolean occupied,
        String licensePlate
) {}
