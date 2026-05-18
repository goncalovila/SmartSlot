package ua.ies.smartslot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ua.ies.smartslot.model.Subscription;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserId(Long userId);

    List<Subscription> findBySpotSectionFloorParkId(Long parkId);

    Subscription findByIdAndSpotSectionFloorParkId(Long subId, Long spotId);

    Subscription findByUserIdAndSpotId(Long userId, Long spotId);

    Subscription findByIdAndUserId(Long subId, Long userId);

    boolean existsByIdAndUser_Id(Long subId, Long userId);
<<<<<<< HEAD
}
=======

    Subscription findBySpotId(Long spotId);
}
>>>>>>> origin/develop
