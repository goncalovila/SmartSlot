package ua.ies.smartslot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.AllArgsConstructor;
import ua.ies.smartslot.dto.CreateVehicleDTO;
import ua.ies.smartslot.dto.VehicleResponseDTO;
import ua.ies.smartslot.model.Vehicle;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.repository.VehicleRepository;

@Service
@AllArgsConstructor
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public List<VehicleResponseDTO> getClientVehicles(Long userId){
        List<Vehicle> vehicles= vehicleRepository.getVehiclesByUser(userId);
        List<VehicleResponseDTO> vehiclesDTO= new ArrayList<>();
        for(Vehicle vehicle: vehicles){
            vehiclesDTO.add(new VehicleResponseDTO(vehicle.getId(), vehicle.getLicensePlate()));
        }

        return vehiclesDTO;
    }

    public VehicleResponseDTO addVehicle(Long userId, CreateVehicleDTO vehicleDTO){
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Vehicle vehicle= new Vehicle(vehicleDTO.getLicensePlate(), user);
        vehicleRepository.save(vehicle);

        return new VehicleResponseDTO(vehicle.getId(), vehicle.getLicensePlate());
    }

    public void deleteVehicle(Long clientId, Long vehicleId){
        Vehicle vehicle= vehicleRepository.findByIdAndOwnerId(vehicleId, clientId);
        if(vehicle == null){
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado");
        }

        vehicleRepository.delete(vehicle);
    }
}
