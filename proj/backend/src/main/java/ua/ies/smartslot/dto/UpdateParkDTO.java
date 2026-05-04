package ua.ies.smartslot.dto;

import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateParkDTO {
    private String name;
    private String address;
    private LocalTime openTime;
    private LocalTime closureTime;
    private Double subscriptionValue;
}
