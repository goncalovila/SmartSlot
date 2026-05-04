package ua.ies.smartslot.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ua.ies.smartslot.enums.Role;

@AllArgsConstructor
@Getter
@Setter
public class CreateUserResponseDTO {
    private Long id;

    private String name;

    private String email;

    private Role role;
}
