package ua.ies.smartslot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.ies.smartslot.model.Floor;

@Repository
public interface FloorRepository extends JpaRepository<Floor, Long> {

    boolean existsByIdAndParkId(Long floorId, Long parkId);

    Floor findByIdAndParkId(Long id, Long parkId);
}