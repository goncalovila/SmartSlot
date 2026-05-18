package ua.ies.smartslot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ua.ies.smartslot.enums.Visibility;

@AllArgsConstructor
@Getter
public class ParkNameDTO {
    private long id;

    private String name;

    private Visibility visibility;
}
