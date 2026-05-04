package ua.ies.smartslot.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.ies.smartslot.enums.SpotType;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpotResponseDTO {
    private Long id;
    private String name;
    private SpotType type;
}