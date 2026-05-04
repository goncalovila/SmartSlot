package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class CreateSectionDTO {

    private String name;

    private List<CreateParkingSpotDTO> spots;

}
