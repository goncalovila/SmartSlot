package ua.ies.smartslot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import ua.ies.smartslot.enums.InviteStatus;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Invite {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true)
    private String token;
    
    @NotNull
    private InviteStatus status;

    @NotNull
    private LocalDateTime creationDate;
    
    @NotNull
    private LocalDateTime expireDate;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    public Invite(String token, InviteStatus status) {
        this.token = token;
        this.status = status;
        this.creationDate = LocalDateTime.now();
        this.expireDate = LocalDateTime.now().plusDays(2);
    }
}