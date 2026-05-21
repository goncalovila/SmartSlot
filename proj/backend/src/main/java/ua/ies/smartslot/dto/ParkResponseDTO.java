package ua.ies.smartslot.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import ua.ies.smartslot.enums.Visibility;

import java.time.LocalTime;

@Data
@AllArgsConstructor
public class ParkResponseDTO {
    private Long id;
    private String name;
    private String address;
    private LocalTime openTime;
    private LocalTime closureTime;
    private String manager_email;
    private Double subscriptionValue;
    private Visibility visibility;
}