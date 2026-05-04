package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;

@Setter
@Getter
public class CreateParkDTO {
    private String name;

    private String address;

    private LocalTime openTime;

    private LocalTime closureTime;

    private Double subscriptionValue;

    private List<CreateFloorDTO> floors;

}
