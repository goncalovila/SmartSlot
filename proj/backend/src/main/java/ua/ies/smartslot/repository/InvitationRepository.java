package ua.ies.smartslot.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ua.ies.smartslot.enums.InviteStatus;
import ua.ies.smartslot.model.Invite;


public interface InvitationRepository extends JpaRepository<Invite, Long>{
    Invite findByToken(String token);

    List<Invite> findByStatusAndExpireDateBefore(InviteStatus status, LocalDateTime date);
}
