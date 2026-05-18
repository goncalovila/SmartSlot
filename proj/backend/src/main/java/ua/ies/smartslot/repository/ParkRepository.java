package ua.ies.smartslot.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ua.ies.smartslot.model.Park;


public interface ParkRepository extends JpaRepository<Park, Long> {
    Park findByManagerId(Long managerId);

    // Join fetch faz com que seja retirada da base de dados os dados do parque, pisos, secções e lugares, de uma vez só
    @Query("""
        SELECT DISTINCT p
        FROM Park p
        LEFT JOIN FETCH p.floors f
        LEFT JOIN FETCH f.sections s
        LEFT JOIN FETCH s.spots sp
        WHERE p.id = :id
    """)
    Optional<Park> findByIdWithFullInfo(@Param("id") Long id); 
<<<<<<< HEAD
=======

>>>>>>> origin/develop
}
