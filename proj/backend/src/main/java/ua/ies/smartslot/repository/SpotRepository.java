package ua.ies.smartslot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.ies.smartslot.dto.SpotCountDTO;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.ParkingSpot;

import java.util.List;

public interface SpotRepository extends JpaRepository<ParkingSpot, Long> {

    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.state = :state")
    long countByParkIdAndState(@Param("parkId") Long parkId, @Param("state") SpotState state);

    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.occupied = true AND ps.state = ua.ies.smartslot.enums.SpotState.ACTIVE")
    long countOccupiedByParkId(@Param("parkId") Long parkId);

    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.type = :type AND ps.occupied = true AND ps.state = ua.ies.smartslot.enums.SpotState.ACTIVE")
    long countOccupiedByParkIdAndType(@Param("parkId") Long parkId, @Param("type") SpotType type);

    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.type = :type AND ps.state = :state")
    long countByParkIdAndTypeAndState(@Param("parkId") Long parkId, @Param("type") SpotType type,
            @Param("state") SpotState state);

    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.state = :state AND ps.occupied = true")
    long countOccupiedByParkIdAndState(@Param("parkId") Long parkId, @Param("state") SpotState state);

<<<<<<< HEAD
    // Finds ParkingSpots across all sections of the floor with the matching floorId
    List<ParkingSpot> findBySection_FloorId(Long floorId);
=======
    @Query("SELECT p FROM ParkingSpot p WHERE p.section.floor.id = :floorId ORDER BY p.name ASC")
    List<ParkingSpot> findSpotsByFloorIdOrdered(@Param("floorId") Long floorId);
>>>>>>> origin/develop

    // Queries for analytics layer and general use
    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId")
    long countSpotsById(@Param("parkId") Long parkId);

    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.type = :type")
    long countSpotsByIdAndType(@Param("parkId") Long parkId, @Param("type") SpotType type);

<<<<<<< HEAD
    @Query("SELECT COUNT(ps) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId AND ps.occupied = true")
    long countOccupiedSpotsById(@Param("parkId") Long parkId);

=======
>>>>>>> origin/develop
    @Query("SELECT new ua.ies.smartslot.dto.SpotCountDTO(ps.type, COUNT(ps)) FROM ParkingSpot ps WHERE ps.section.floor.park.id = :parkId GROUP BY ps.type")
    List<SpotCountDTO> countSpotsByType(@Param("parkId") Long parkId);

    @Query("SELECT s.section.floor.park.manager.id FROM ParkingSpot s WHERE s.id = :spotId")
    long findManagerIdById(@Param("spotId") Long spotId);

    ParkingSpot findByIdAndSectionFloorParkId(Long spotId, Long parkId);

    List<ParkingSpot> findBySectionFloorParkId(Long parkId);
<<<<<<< HEAD
=======

    @Query("SELECT s.id FROM ParkingSpot s")
    List<Long> findAllIds();
>>>>>>> origin/develop
}

