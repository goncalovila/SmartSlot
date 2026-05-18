package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Visibility;
>>>>>>> origin/develop

import java.time.LocalTime;
import java.util.List;

@Setter
@Getter
public class CreateParkDTO {
    private String name;

    private String address;

    private LocalTime openTime;

    private LocalTime closureTime;

    private Double subscriptionValue;

<<<<<<< HEAD
=======
    private Visibility visibility;

>>>>>>> origin/develop
    private List<CreateFloorDTO> floors;

}
