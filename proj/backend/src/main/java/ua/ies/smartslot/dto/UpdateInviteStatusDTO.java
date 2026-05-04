package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;
import ua.ies.smartslot.enums.InviteStatus;

@Setter
@Getter
public class UpdateInviteStatusDTO {
    private InviteStatus status;

}
