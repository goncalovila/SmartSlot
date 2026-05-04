package ua.ies.smartslot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ua.ies.smartslot.model.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>{

    @Query("SELECT v FROM Vehicle v WHERE v.owner.id = :ownerId")
    List<Vehicle> getVehiclesByUser(@Param("ownerId") Long ownerId); 

    Vehicle findByIdAndOwnerId(Long id, Long ownerId);
}
