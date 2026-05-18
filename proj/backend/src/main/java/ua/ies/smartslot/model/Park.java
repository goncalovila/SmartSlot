package ua.ies.smartslot.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
<<<<<<< HEAD

=======
>>>>>>> origin/develop
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Visibility;


>>>>>>> origin/develop

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
<<<<<<< HEAD
@Entity()
=======
@Entity
>>>>>>> origin/develop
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

<<<<<<< HEAD
=======
    @NotNull
    @Enumerated(EnumType.STRING)
    private Visibility visibility;

>>>>>>> origin/develop
    @OneToOne(mappedBy = "park")
    @JoinColumn(name = "manager_id")
    @NotNull
    private User manager;

    @OneToMany(mappedBy = "park", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Floor> floors = new ArrayList<>();

<<<<<<< HEAD
    public void addFloor(Floor floor){
=======
    @ManyToMany
    @JoinTable(
        name = "park_authorized_clients",
        joinColumns = @JoinColumn(name = "park_id"),
        inverseJoinColumns = @JoinColumn(name = "client_id")
    )
    private List<User> authorizedClients;

    public void addFloor(Floor floor) {
>>>>>>> origin/develop
        floors.add(floor);
        floor.setPark(this);
    }

<<<<<<< HEAD
}
=======
    public void addAuthorizedClient(User user) {
        if (authorizedClients == null) {
            authorizedClients = new ArrayList<>();
        }
        if (!authorizedClients.contains(user)) {
            authorizedClients.add(user);
            user.addAuthorizedParks(this);
        }
    }

    public void removeAuthorizedClient(User user) {
        if (authorizedClients != null) {
            authorizedClients.remove(user);
            user.removeAuthorizedPark(this);
        }
    }

    public void setVisibility(Visibility visibility){
        if(visibility == Visibility.PUBLIC){
            for(User user: authorizedClients){
                user.removeAuthorizedPark(this);
            }
            authorizedClients= null;
        }
        this.visibility= visibility;
    }
}
>>>>>>> origin/develop
