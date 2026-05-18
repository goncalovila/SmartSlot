package ua.ies.smartslot.service;

import ua.ies.smartslot.repository.InvitationRepository;
import ua.ies.smartslot.dto.AcceptInviteDTO;
import ua.ies.smartslot.dto.CreateInviteDTO;
import ua.ies.smartslot.dto.SendInviteDTO;
<<<<<<< HEAD
import ua.ies.smartslot.dto.UpdateInviteStatusDTO;
=======
>>>>>>> origin/develop
import ua.ies.smartslot.dto.ValidateTokenDTO;
import ua.ies.smartslot.model.Invite;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.enums.InviteStatus;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
<<<<<<< HEAD
=======
import org.springframework.beans.factory.annotation.Value;
>>>>>>> origin/develop
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mail.javamail.JavaMailSender;
<<<<<<< HEAD
=======
import org.springframework.scheduling.annotation.Scheduled;
>>>>>>> origin/develop
import org.springframework.mail.SimpleMailMessage;

@Service
public class AccessControlService {

    @Autowired
    private JavaMailSender mailSender;
<<<<<<< HEAD
=======

    @Value("${frontend.url}")
    private String frontendUrl;
>>>>>>> origin/develop
    
    private final InvitationRepository invitationRepository;
    private final UserService userService;
    private final ParkManagementService parkManagementService;

    public AccessControlService(InvitationRepository invitationRepository, UserService userService, ParkManagementService parkManagementService){
        this.invitationRepository= invitationRepository;
        this.userService= userService;
        this.parkManagementService= parkManagementService;
    }

    @Transactional
    public void saveInvite(CreateInviteDTO createInviteDTO){
        String token = UUID.randomUUID().toString();
        Invite invite= new Invite(token, InviteStatus.PENDING);

        invitationRepository.save(invite);

        sendEmail(token, createInviteDTO.getEmail());
    }

    private void sendEmail(String token, String email){
        // Trocar link
<<<<<<< HEAD
        String link= "https://cenaFrontend/register?token=" + token;
=======
        String link= frontendUrl + "/createManagerPark?token=" + token;
>>>>>>> origin/develop

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Convite para registo na SmartSlot");
            message.setText(
                "Foi convidado para se tornar Gestor na SmartSlot.\n\n" +
                "Regista-te aqui:\n" + link
            );

            mailSender.send(message);

        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao enviar email");
        }
    }

    public List<SendInviteDTO> getInvites(){
        List<Invite> invites= invitationRepository.findAll();

        List<SendInviteDTO> inviteDTOs= new ArrayList<>();

        for(Invite invite: invites){
<<<<<<< HEAD
=======
            if (
                invite.getStatus() == InviteStatus.PENDING &&
                invite.getExpireDate().isBefore(LocalDateTime.now())
            ) {
                invite.setStatus(InviteStatus.EXPIRED);

                invitationRepository.save(invite);
            }

>>>>>>> origin/develop
            User manager= invite.getUser();
            if(manager != null){
                inviteDTOs.add(new SendInviteDTO(invite.getId(), invite.getStatus(), invite.getCreationDate(), invite.getExpireDate(), invite.getUser().getEmail()));
            }else{
                inviteDTOs.add(new SendInviteDTO(invite.getId(), invite.getStatus(), invite.getCreationDate(), invite.getExpireDate(), null));
            }
        }

        return inviteDTOs;
    }

<<<<<<< HEAD
    public void updateStatus(Long id, UpdateInviteStatusDTO updateInviteStatusDTO){
        Invite invite= invitationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convite não encontrado"));

        invite.setStatus(updateInviteStatusDTO.getStatus());
=======
    public void cancelInvite(Long id){
        Invite invite= invitationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convite não encontrado"));
        
        if(invite.getStatus() != InviteStatus.PENDING){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas é possível cancelar convites pendentes");
        }

        invite.setStatus(InviteStatus.CANCELLED);
>>>>>>> origin/develop

        invitationRepository.save(invite);
    }

    public ValidateTokenDTO validateToken(String token){
        Invite invite = Optional.ofNullable(invitationRepository.findByToken(token))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convite não encontrado"));

        boolean isValid = invite.getStatus() == InviteStatus.PENDING
            && invite.getExpireDate().isAfter(LocalDateTime.now());

        ValidateTokenDTO response= new ValidateTokenDTO(isValid);

        return response;
    }

    @Transactional
    public void acceptInvite(AcceptInviteDTO acceptInviteDTO, String token){
        Invite invite = Optional.ofNullable(invitationRepository.findByToken(token))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convite não encontrado"));

<<<<<<< HEAD
=======
        if(invite.getStatus() != InviteStatus.PENDING){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Convite inválido");
        }

>>>>>>> origin/develop
        User manager= userService.saveInvitedUser(acceptInviteDTO.getManager(), invite);

        parkManagementService.savePark(acceptInviteDTO.getPark(), manager);
        invite.setStatus(InviteStatus.ACCEPTED);

        invitationRepository.save(invite);
    }
<<<<<<< HEAD
=======

    @Scheduled(fixedRate = 3600000)
    public void expireInvites() {

        List<Invite> expiredInvites =
            invitationRepository
                .findByStatusAndExpireDateBefore(
                    InviteStatus.PENDING,
                    LocalDateTime.now()
                );

        if (expiredInvites.isEmpty()) {
            return;
        }

        for (Invite invite : expiredInvites) {
            invite.setStatus(InviteStatus.EXPIRED);
        }

        invitationRepository.saveAll(expiredInvites);
    }
>>>>>>> origin/develop
}
