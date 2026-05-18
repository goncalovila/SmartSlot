package ua.ies.smartslot.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AlertDTO {
    private Long id;

    private LocalDateTime alertTime;

    private String abusiveLicensePlate;

    private boolean resolved;

    private Long spotId;
<<<<<<< HEAD
=======

    private String spotName;

    private String sectionName;

    private String floorName;
>>>>>>> origin/develop
}
