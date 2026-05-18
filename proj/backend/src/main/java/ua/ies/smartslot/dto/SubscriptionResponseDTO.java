package ua.ies.smartslot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class SubscriptionResponseDTO {
    private Long id;
    private LocalDate startDate;
    private SpotResponseDTO spot;
<<<<<<< HEAD
}
=======
    private String parkName;
}
>>>>>>> origin/develop
