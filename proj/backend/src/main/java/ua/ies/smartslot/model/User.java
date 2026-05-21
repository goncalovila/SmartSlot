package ua.ies.smartslot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;

import java.util.ArrayList;
import java.util.List;
import ua.ies.smartslot.enums.Role;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "SS_User")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    @NotBlank
    private String name;


    @Column(unique = true)
    @NotBlank
    private String email;


    @NotBlank
    private String passwordHash;


    @NotNull
    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToOne
    @JoinColumn(name = "park_id") 
    private Park park;

    @ManyToMany(mappedBy = "authorizedClients")
    private List<Park> authorizedParks = new ArrayList<>();

    public User(String name, String email, String passwordHash, Role role) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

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
}