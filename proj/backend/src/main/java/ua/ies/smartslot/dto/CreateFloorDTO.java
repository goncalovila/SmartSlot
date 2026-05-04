package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class CreateFloorDTO {
    
    private String name;

    private List<CreateSectionDTO> sections;

}
