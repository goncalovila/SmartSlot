package ua.ies.smartslot.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Visibility;

>>>>>>> origin/develop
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
<<<<<<< HEAD
=======
    private Visibility visibility;
>>>>>>> origin/develop
}