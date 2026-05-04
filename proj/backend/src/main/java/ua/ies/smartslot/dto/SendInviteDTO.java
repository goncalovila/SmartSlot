package ua.ies.smartslot.dto;

import ua.ies.smartslot.enums.InviteStatus;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SendInviteDTO {
    private Long id;

    private InviteStatus status;

    private LocalDateTime creationDate;

    private LocalDateTime expireDate;

    private String manager_email;
}
