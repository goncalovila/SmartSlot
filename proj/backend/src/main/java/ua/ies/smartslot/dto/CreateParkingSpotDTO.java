package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;
import ua.ies.smartslot.enums.SpotType;

@Setter
@Getter
public class CreateParkingSpotDTO {
    private String name;

    private SpotType type;

    private boolean bookable;
}
