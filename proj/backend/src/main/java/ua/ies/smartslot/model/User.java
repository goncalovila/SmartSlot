package ua.ies.smartslot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
<<<<<<< HEAD
import jakarta.persistence.OneToMany;
=======
import jakarta.persistence.ManyToMany;
>>>>>>> origin/develop
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
<<<<<<< HEAD
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.CascadeType;
import java.util.List;
import ua.ies.smartslot.enums.Role;

=======
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;

import java.util.ArrayList;
import java.util.List;
import ua.ies.smartslot.enums.Role;


>>>>>>> origin/develop
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "SS_User")
<<<<<<< HEAD
=======

>>>>>>> origin/develop
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

<<<<<<< HEAD
    @NotBlank
    private String name;

=======

    @NotBlank
    private String name;


>>>>>>> origin/develop
    @Column(unique = true)
    @NotBlank
    private String email;

<<<<<<< HEAD
    @NotBlank
    private String passwordHash;

=======

    @NotBlank
    private String passwordHash;


>>>>>>> origin/develop
    @NotNull
    @Enumerated(EnumType.STRING)
    private Role role;

<<<<<<< HEAD
=======

>>>>>>> origin/develop
    @OneToOne
    @JoinColumn(name = "park_id") 
    private Park park;

<<<<<<< HEAD
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Vehicle> vehicles;
=======
    @ManyToMany(mappedBy = "authorizedClients")
    private List<Park> authorizedParks = new ArrayList<>();
>>>>>>> origin/develop

    public User(String name, String email, String passwordHash, Role role) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }
<<<<<<< HEAD
=======

    public void addAuthorizedParks(Park park){
        if(!authorizedParks.contains(park)){
            authorizedParks.add(park);
        }
    }

    public void removeAuthorizedPark(Park park) {
        if (authorizedParks != null) {
            authorizedParks.remove(park);
        }
    }
>>>>>>> origin/develop
}