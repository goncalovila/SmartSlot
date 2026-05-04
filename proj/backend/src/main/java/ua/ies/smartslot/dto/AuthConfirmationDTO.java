package ua.ies.smartslot.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthConfirmationDTO {
    private String username;
    
    private List<String> authorities;
}
