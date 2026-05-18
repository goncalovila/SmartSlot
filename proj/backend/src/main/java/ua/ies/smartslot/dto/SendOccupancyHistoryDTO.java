package ua.ies.smartslot.dto;

<<<<<<< HEAD
=======
import java.time.LocalTime;
>>>>>>> origin/develop
import java.util.List;

import ua.ies.smartslot.enums.SpotType;

public class SendOccupancyHistoryDTO {

    private SpotType type;

    private long totalSpots;

    private boolean isLive;
<<<<<<< HEAD
    
    private List<OccupancyHistoryPointDTO> points;

    public SendOccupancyHistoryDTO(SpotType type, long totalSpots, List<OccupancyHistoryPointDTO> points, boolean isLive) {
=======

    private LocalTime openTime;

    private LocalTime closureTime;

    private List<OccupancyHistoryPointDTO> points;

    public SendOccupancyHistoryDTO(SpotType type, long totalSpots, List<OccupancyHistoryPointDTO> points, boolean isLive, LocalTime openTime, LocalTime closureTime) {
>>>>>>> origin/develop
        this.type = type;
        this.totalSpots = totalSpots;
        this.points = points;
        this.isLive= isLive;
<<<<<<< HEAD
=======
        this.openTime= openTime;
        this.closureTime= closureTime;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public LocalTime getClosureTime() {
        return closureTime;
>>>>>>> origin/develop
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
