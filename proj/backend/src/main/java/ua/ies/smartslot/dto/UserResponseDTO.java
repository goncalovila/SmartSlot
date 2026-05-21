package ua.ies.smartslot.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import ua.ies.smartslot.enums.Role;

@AllArgsConstructor
@Getter
public class UserResponseDTO {
    private Long id;

    private String name;

    private String email;

    private Role role;
}
