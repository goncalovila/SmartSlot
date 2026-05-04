package ua.ies.smartslot.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Alert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotNull
    private LocalDateTime alertTime;

    @NotBlank
    private String abusiveLicensePlate;

    @NotNull
    private boolean resolved;

    @ManyToOne
    private ParkingSpot spot;

    public Alert(String abusiveLicensePlate, ParkingSpot spot){
        alertTime= LocalDateTime.now();
        resolved= false;
        this.abusiveLicensePlate= abusiveLicensePlate;
        this.spot= spot;
    }
}
