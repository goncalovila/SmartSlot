package ua.ies.smartslot.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

<<<<<<< HEAD
import ua.ies.smartslot.enums.SpotType;
=======
>>>>>>> origin/develop
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.OccupancyEventId;

public interface OccupancyReadingRepository extends JpaRepository<OccupancyEvent, OccupancyEventId>{
    @Query(value = """
        SELECT oe.*
        FROM occupancy_event oe
        JOIN parking_spot ps ON ps.id = oe.parking_spot_id
        JOIN section s ON s.id = ps.section_id
        JOIN floor f ON f.id = s.floor_id
        WHERE f.park_id = :parkId
          AND oe.time <= :instant
        ORDER BY oe.time ASC
        """, nativeQuery = true)
    List<OccupancyEvent> findEventsUntilInstantByPark(@Param("parkId") Long parkId, @Param("instant") Instant instant);

    
    @Query(value = """
        SELECT oe.*
        FROM occupancy_event oe
        JOIN parking_spot ps ON ps.id = oe.parking_spot_id
        JOIN section s ON s.id = ps.section_id
        JOIN floor f ON f.id = s.floor_id
        WHERE f.park_id = :parkId
        AND ps.type = :type
        AND oe.time <= :instant
        ORDER BY oe.time ASC
        """, nativeQuery = true)
<<<<<<< HEAD
    List<OccupancyEvent> findEventsUntilInstantByParkAndType(@Param("parkId") Long parkId, @Param("type") SpotType type, @Param("instant") Instant instant);  
=======
    List<OccupancyEvent> findEventsUntilInstantByParkAndType(@Param("parkId") Long parkId, @Param("type") String type, @Param("instant") Instant instant);  
>>>>>>> origin/develop
    
    @Query(value = """
        SELECT oe.*
        FROM occupancy_event oe
        JOIN parking_spot ps ON ps.id = oe.parking_spot_id
        JOIN section s ON s.id = ps.section_id
        JOIN floor f ON f.id = s.floor_id
        WHERE f.park_id = :parkId
        ORDER BY oe.time ASC, oe.occupied DESC
        """, nativeQuery = true)
    List<OccupancyEvent> findEventsOrderByTime(@Param("parkId") Long parkId);

    @Query(value = """
        SELECT COUNT(*)
        FROM occupancy_event oe
        JOIN parking_spot ps ON ps.id = oe.parking_spot_id
        JOIN section s ON s.id = ps.section_id
        JOIN floor f ON f.id = s.floor_id
        WHERE f.park_id = :parkId
        AND oe.occupied = true
        """, nativeQuery = true)
    long countOccupiedEventsByPark(@Param("parkId") Long parkId);
}
