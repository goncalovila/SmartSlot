package ua.ies.smartslot.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SectionFullInfoDTO {
    private Long id;
    private String name;
    private int numSpots;
    private Map<String, Integer> spotsPerTypeAndBookable;
}
