package ua.ies.smartslot.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FloorResponseDTO {
    private Long id;
    private String name;
    private List<SectionResponseDTO> sections;
}