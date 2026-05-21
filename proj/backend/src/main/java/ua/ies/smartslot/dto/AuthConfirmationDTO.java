package ua.ies.smartslot.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthConfirmationDTO {
    private String name;
    
    private String email;
    
    private List<String> authorities;

    private ParkNameDTO park;
}
