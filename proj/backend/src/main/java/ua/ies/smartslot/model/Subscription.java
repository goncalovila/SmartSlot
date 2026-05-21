package ua.ies.smartslot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.time.ZoneId;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate startDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @OneToOne
    @JoinColumn(name = "spot_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ParkingSpot spot;

    public Subscription(User user, ParkingSpot spot){
        this.startDate= LocalDate.now(ZoneId.of("Europe/Lisbon"));
        this.user= user;
        this.spot= spot;
    }
}
