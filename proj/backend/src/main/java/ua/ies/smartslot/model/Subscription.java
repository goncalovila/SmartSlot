package ua.ies.smartslot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
<<<<<<< HEAD
=======
import java.time.ZoneId;
>>>>>>> origin/develop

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
<<<<<<< HEAD
        this.startDate= LocalDate.now();
        this.user= user;
        this.spot= spot;
    }
}
=======
        this.startDate= LocalDate.now(ZoneId.of("Europe/Lisbon"));
        this.user= user;
        this.spot= spot;
    }
}
>>>>>>> origin/develop
