package ua.ies.smartslot.model;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "occupancy_event")
@IdClass(OccupancyEventId.class)
public class OccupancyEvent {

    @Id
    @NotNull
    private Instant time;

    @Id
    @NotNull
    private Long parkingSpotId;

    @NotNull
    private Boolean occupied;

    private String licensePlate;

    public OccupancyEvent(Instant time, Long parkingSpotId, Boolean occupied, String licensePlate) {
        this.time = time;
        this.parkingSpotId = parkingSpotId;
        this.occupied = occupied;
        this.licensePlate = licensePlate;
    }
<<<<<<< HEAD
=======

>>>>>>> origin/develop
}
