package ua.ies.smartslot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.ies.smartslot.model.Alert;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    List<Alert> findBySpotSectionFloorParkIdAndResolvedFalse(Long parkId);
    
    List<Alert> findBySpotSectionFloorParkId(Long parkId);

    Alert findByIdAndSpotSectionFloorParkId(Long id, Long parkId);
<<<<<<< HEAD
}
=======

    Alert findFirstBySpotIdAndResolvedFalseOrderByAlertTimeDesc(Long spotId);
}
>>>>>>> origin/develop
