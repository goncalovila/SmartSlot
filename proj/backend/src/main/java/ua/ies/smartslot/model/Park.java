package ua.ies.smartslot.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity()
public class Park {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    @NotNull
    private LocalTime openTime;

    @NotNull
    private LocalTime closureTime;

    private Double subscriptionValue;

    @OneToOne(mappedBy = "park")
    @JoinColumn(name = "manager_id")
    @NotNull
    private User manager;

    @OneToMany(mappedBy = "park", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Floor> floors = new ArrayList<>();

    public void addFloor(Floor floor){
        floors.add(floor);
        floor.setPark(this);
    }

}