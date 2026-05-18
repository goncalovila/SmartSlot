package ua.ies.smartslot.dto;

import java.time.LocalTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Visibility;
>>>>>>> origin/develop

@Getter
@AllArgsConstructor
public class ParkFullInfoDTO {
    private Long id;

    private String name;

    private String address;

    private LocalTime openTime;

    private LocalTime closureTime;

    private Double subscriptionValue;

<<<<<<< HEAD
=======
    private Visibility visibility;

>>>>>>> origin/develop
    private List<FloorFullInfoDTO> floors;
}
