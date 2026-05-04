package ua.ies.smartslot.dto;

import java.util.List;

import ua.ies.smartslot.enums.SpotType;

public class SendOccupancyHistoryDTO {

    private SpotType type;

    private long totalSpots;

    private boolean isLive;
    
    private List<OccupancyHistoryPointDTO> points;

    public SendOccupancyHistoryDTO(SpotType type, long totalSpots, List<OccupancyHistoryPointDTO> points, boolean isLive) {
        this.type = type;
        this.totalSpots = totalSpots;
        this.points = points;
        this.isLive= isLive;
    }

    public SpotType getType() {
        return type;
    }

    public long getTotalSpots() {
        return totalSpots;
    }

    public List<OccupancyHistoryPointDTO> getPoints() {
        return points;
    }

    public boolean isLive() {
        return isLive;
    }  
}
