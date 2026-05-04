package ua.ies.smartslot.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FloorFullInfoDTO {
    private Long id;
    private String name;
    private int numSpots;  
    private List<SectionFullInfoDTO> sections;  
}
