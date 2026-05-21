package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;
import ua.ies.smartslot.enums.Visibility;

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

    private Visibility visibility;

    private List<CreateFloorDTO> floors;

}
