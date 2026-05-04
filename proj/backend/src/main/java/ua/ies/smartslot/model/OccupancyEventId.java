package ua.ies.smartslot.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OccupancyEventId implements Serializable {

    private Long parkingSpotId;
    private Instant time;

    public OccupancyEventId(Long parkingSpotId, Instant time) {
        this.parkingSpotId = parkingSpotId;
        this.time = time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OccupancyEventId)) return false;
        OccupancyEventId that = (OccupancyEventId) o;
        return Objects.equals(parkingSpotId, that.parkingSpotId) &&
               Objects.equals(time, that.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parkingSpotId, time);
    }
}