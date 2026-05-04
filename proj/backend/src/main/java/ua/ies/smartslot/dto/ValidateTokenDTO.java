package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ValidateTokenDTO {
    private boolean isValid;
 
    public ValidateTokenDTO(boolean isValid) {
        this.isValid = isValid;
    }


}
