package ua.ies.smartslot.dto;

import ua.ies.smartslot.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class LoginResponseDTO {
    private Long id;
    private String email;
    private Role role;
    private String token;
}
