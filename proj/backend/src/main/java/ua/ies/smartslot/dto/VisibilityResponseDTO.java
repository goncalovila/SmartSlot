package ua.ies.smartslot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ua.ies.smartslot.enums.Visibility;

@AllArgsConstructor
@Getter
public class VisibilityResponseDTO {
    private Long parkId;

    private Visibility visibility;
}