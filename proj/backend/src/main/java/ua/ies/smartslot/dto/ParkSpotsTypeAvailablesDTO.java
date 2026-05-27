package ua.ies.smartslot.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import ua.ies.smartslot.enums.SpotType;

@Data
@AllArgsConstructor
public class ParkSpotsTypeAvailablesDTO {
    private List<SpotType> spotTypesAvailable;
}
