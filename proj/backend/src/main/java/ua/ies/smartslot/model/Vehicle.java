package ua.ies.smartslot.model;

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
    private User owner;
    
    public Vehicle(String licensePlate, User owner){
        this.licensePlate= licensePlate;
        this.owner= owner;
    }
}
