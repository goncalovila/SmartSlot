package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OccupancySummaryDTO {
    /*
    This DTO is a short form representation of the Park entity
    It is used on the main page, where various parks are listed
    */
    private Long id;
    private String name;
    private String address;

    // Number of active slots (NOT BOOKED)
    private long activeCount;
    // Number of occupied slots
    private long occupiedCount;

    // serialized as the attribute 'available' and represents the number of available spots
    public long getAvailable() {
        return activeCount - occupiedCount;
    }
}
