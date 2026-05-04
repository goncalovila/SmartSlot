package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AcceptInviteDTO {
    // Manager
    private CreateUserDTO manager;

    // Park
    private CreateParkDTO park;

}
