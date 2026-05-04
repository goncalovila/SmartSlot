package ua.ies.smartslot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ua.ies.smartslot.model.Invite;


public interface InvitationRepository extends JpaRepository<Invite, Long>{
    Invite findByToken(String token);
}
