package ua.ies.smartslot.model;

<<<<<<< HEAD
=======
import java.util.ArrayList;
import java.util.List;

>>>>>>> origin/develop
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;

@Setter
@Getter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@Entity
public class ParkingSpot{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    private SpotType type;

    @NotNull
    @Enumerated(EnumType.STRING)
    private SpotState state;

    private boolean bookable;

    private boolean occupied;

    private String licensePlate;

    @ManyToOne
    @JoinColumn(name = "section_id")
    private Section section;

<<<<<<< HEAD
=======
    @OneToMany(mappedBy = "spot", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Alert> alerts = new ArrayList<>();

>>>>>>> origin/develop
    public ParkingSpot(String name, SpotType type, Section section, boolean bookable) {
        this.name = name;
        this.type = type;
        this.state = SpotState.ACTIVE;
        this.bookable = bookable;
        this.section= section;

        this.occupied = false;
    }

}