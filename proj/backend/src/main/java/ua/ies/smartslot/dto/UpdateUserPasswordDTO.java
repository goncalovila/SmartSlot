package ua.ies.smartslot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UpdateUserPasswordDTO {
    private String oldPassword;

    private String newPassword;
}
