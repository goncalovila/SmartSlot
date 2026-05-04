package ua.ies.smartslot.dto;

import java.time.LocalTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ParkFullInfoDTO {
    private Long id;

    private String name;

    private String address;

    private LocalTime openTime;

    private LocalTime closureTime;

    private Double subscriptionValue;

    private List<FloorFullInfoDTO> floors;
}
