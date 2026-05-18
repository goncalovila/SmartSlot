package ua.ies.smartslot.model;

<<<<<<< HEAD
=======
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

>>>>>>> origin/develop
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String licensePlate;

    @ManyToOne
    @JoinColumn(name = "user_id")
<<<<<<< HEAD
=======
    @OnDelete(action = OnDeleteAction.CASCADE)
>>>>>>> origin/develop
    private User owner;
    
    public Vehicle(String licensePlate, User owner){
        this.licensePlate= licensePlate;
        this.owner= owner;
    }
}
