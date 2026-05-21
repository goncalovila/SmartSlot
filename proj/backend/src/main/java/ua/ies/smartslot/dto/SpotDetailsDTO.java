package ua.ies.smartslot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;

@Getter
@Setter
@AllArgsConstructor
public class SpotDetailsDTO {
    /*
    Spot details for manager's floor view (detailed dashboard)
     */
    private Long id;
    private String name;
    private String licensePlate;
    private boolean occupied;
    private boolean bookable;
    private SpotState state;
    private SpotType type;
}
