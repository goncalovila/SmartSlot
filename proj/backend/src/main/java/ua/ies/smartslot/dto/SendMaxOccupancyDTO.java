package ua.ies.smartslot.dto;

import java.util.Map;

public class SendMaxOccupancyDTO {
    private Map<String, Integer> maxOccupancy;

    public SendMaxOccupancyDTO(Map<String, Integer> maxOccupancy) {
        this.maxOccupancy = maxOccupancy;
    }

    public Map<String, Integer> getMaxOccupancy() {
        return maxOccupancy;
    }
}
