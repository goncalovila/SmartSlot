package ua.ies.smartslot.dto;

import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Visibility;
>>>>>>> origin/develop

@Getter
@Setter
public class UpdateParkDTO {
    private String name;
    private String address;
    private LocalTime openTime;
    private LocalTime closureTime;
    private Double subscriptionValue;
<<<<<<< HEAD
=======
    private Visibility visibility;
>>>>>>> origin/develop
}
