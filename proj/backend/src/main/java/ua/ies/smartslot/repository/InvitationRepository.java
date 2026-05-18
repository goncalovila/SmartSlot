package ua.ies.smartslot.repository;

<<<<<<< HEAD
import org.springframework.data.jpa.repository.JpaRepository;

=======
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ua.ies.smartslot.enums.InviteStatus;
>>>>>>> origin/develop
import ua.ies.smartslot.model.Invite;


public interface InvitationRepository extends JpaRepository<Invite, Long>{
    Invite findByToken(String token);
<<<<<<< HEAD
=======

    List<Invite> findByStatusAndExpireDateBefore(InviteStatus status, LocalDateTime date);
>>>>>>> origin/develop
}
