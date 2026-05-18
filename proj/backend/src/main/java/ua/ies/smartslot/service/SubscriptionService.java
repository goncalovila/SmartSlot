package ua.ies.smartslot.service;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.SpotResponseDTO;
import ua.ies.smartslot.dto.SubscriptionResponseDTO;
import ua.ies.smartslot.enums.SpotState;
<<<<<<< HEAD
import ua.ies.smartslot.model.*;
import ua.ies.smartslot.repository.*;
import java.util.ArrayList;
=======
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.model.Subscription;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SpotRepository;
import ua.ies.smartslot.repository.SubscriptionRepository;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.repository.VehicleRepository;
import java.util.ArrayList;
import java.util.Comparator;
>>>>>>> origin/develop
import java.util.List;

@Service
@AllArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;
    private final UserRepository userRepository;
<<<<<<< HEAD
=======
    private final VehicleRepository vehicleRepository;
>>>>>>> origin/develop

    @Transactional
    public SubscriptionResponseDTO subscribe(Long userId, Long spotId) {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        ParkingSpot spot = spotRepository.findById(spotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado"));

<<<<<<< HEAD
        Park park= spot.getSection().getFloor().getPark();
        if(park.getSubscriptionValue() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este parque não disponibiliza subscrição mensal");
        }
        if (subscriptionRepository.findByUserIdAndSpotId(userId, spotId) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O utilizador já tem uma reserva para esse lugar");
        }else if(!spot.isBookable() || spot.getState() == SpotState.BOOKED || spot.getState() == SpotState.INACTIVE){
=======
        return createSubscription(user, spot);
    }

    @Transactional
    public SubscriptionResponseDTO subscribeToPark(Long userId, Long parkId) {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        validateParkSubscriptions(park);

        ParkingSpot spot = findAvailableSubscriptionSpots(parkId).stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este parque não tem lugares disponíveis para subscrição."));

        return createSubscription(user, spot);
    }

    @Transactional(readOnly = true)
    public List<SpotResponseDTO> getAvailableSpotsForSubscription(Long parkId) {
        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        validateParkSubscriptions(park);

        return findAvailableSubscriptionSpots(parkId).stream()
                .map(this::toSpotResponseDTO)
                .toList();
    }

    private SubscriptionResponseDTO createSubscription(User user, ParkingSpot spot) {
        Long userId = user.getId();
        Long spotId = spot.getId();
        Park park= spot.getSection().getFloor().getPark();
        validateParkSubscriptions(park);
        validateUserHasVehicle(userId);

        if (subscriptionRepository.findByUserIdAndSpotId(userId, spotId) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O utilizador já tem uma reserva para esse lugar");
        }else if(!isAvailableForSubscription(spot)){
>>>>>>> origin/develop
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O lugar não está disponível para reserva.");
        }

        spot.setState(SpotState.BOOKED);

        Subscription sub= new Subscription(user, spot);

        subscriptionRepository.save(sub);

<<<<<<< HEAD
        return new SubscriptionResponseDTO(sub.getId(), sub.getStartDate(), new SpotResponseDTO(sub.getSpot().getId(), sub.getSpot().getName(), sub.getSpot().getType()));
=======
        return toSubscriptionResponseDTO(sub);
>>>>>>> origin/develop
    }

    public List<SubscriptionResponseDTO> getClientSubscription(Long userId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        List<Subscription> subscriptions= subscriptionRepository.findByUserId(userId);
        List<SubscriptionResponseDTO> subscriptionsDTOs= new ArrayList<>();
        for(Subscription sub: subscriptions){
<<<<<<< HEAD
            subscriptionsDTOs.add(new SubscriptionResponseDTO(sub.getId(), sub.getStartDate(), new SpotResponseDTO(sub.getSpot().getId(), sub.getSpot().getName(), sub.getSpot().getType())));
=======
            subscriptionsDTOs.add(toSubscriptionResponseDTO(sub));
>>>>>>> origin/develop
        }
        return subscriptionsDTOs;
    }

    public List<SubscriptionResponseDTO> getParkSubscription(Long parkId) {
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Subscription> subscriptions= subscriptionRepository.findBySpotSectionFloorParkId(parkId);
        List<SubscriptionResponseDTO> subscriptionsDTOs= new ArrayList<>();
        for(Subscription sub: subscriptions){
<<<<<<< HEAD
            subscriptionsDTOs.add(new SubscriptionResponseDTO(sub.getId(), sub.getStartDate(), new SpotResponseDTO(sub.getSpot().getId(), sub.getSpot().getName(), sub.getSpot().getType())));
=======
            subscriptionsDTOs.add(toSubscriptionResponseDTO(sub));
>>>>>>> origin/develop
        }
        return subscriptionsDTOs;
    }

    public void deleteClientSubscription(Long userId, Long subId) {
        Subscription sub = subscriptionRepository.findByIdAndUserId(subId, userId);
        if(sub == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscrição não encontrado");
        }
        
        if(!sub.getUser().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem premissão para eliminar esta subscrição");
        }

        cancelSubscription(sub);
    }

    public void deleteManagerSubscription(Long parkId, Long subId) {
        Subscription sub = subscriptionRepository.findByIdAndSpotSectionFloorParkId(subId, parkId);
        if(sub == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscrição não encontrado");
        }

        cancelSubscription(sub);
    }

<<<<<<< HEAD
=======
    @Transactional
    public void cancelParkSubscriptions(Long parkId) {
        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Subscription> subscriptions = subscriptionRepository.findBySpotSectionFloorParkId(parkId);
        for(Subscription sub: subscriptions){
            sub.getSpot().setState(SpotState.ACTIVE);
        }
        subscriptionRepository.deleteAll(subscriptions);

        List<ParkingSpot> spots = spotRepository.findBySectionFloorParkId(parkId);
        for(ParkingSpot spot: spots){
            spot.setBookable(false);
        }

        park.setSubscriptionValue(null);
        spotRepository.saveAll(spots);
        parkRepository.save(park);
    }

>>>>>>> origin/develop
    private void cancelSubscription(Subscription sub) {
        sub.getSpot().setState(SpotState.ACTIVE);
        subscriptionRepository.delete(sub);
    }

<<<<<<< HEAD
}
=======
    private void validateParkSubscriptions(Park park) {
        if(park.getSubscriptionValue() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este parque não disponibiliza subscrição mensal");
        }
    }

    private void validateUserHasVehicle(Long userId) {
        if(vehicleRepository.getVehiclesByUser(userId).isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Registe pelo menos um veículo antes de subscrever.");
        }
    }

    private List<ParkingSpot> findAvailableSubscriptionSpots(Long parkId) {
        return spotRepository.findBySectionFloorParkId(parkId).stream()
                .filter(this::isAvailableForSubscription)
                .sorted(Comparator
                        .comparing((ParkingSpot spot) -> spot.getSection().getFloor().getName())
                        .thenComparing(spot -> spot.getSection().getName())
                        .thenComparing(ParkingSpot::getName))
                .toList();
    }

    private boolean isAvailableForSubscription(ParkingSpot spot) {
        return spot.isBookable()
                && spot.getState() == SpotState.ACTIVE
                && !spot.isOccupied();
    }

    private SpotResponseDTO toSpotResponseDTO(ParkingSpot spot) {
        return new SpotResponseDTO(spot.getId(), spot.getName(), spot.getType());
    }

    private SubscriptionResponseDTO toSubscriptionResponseDTO(Subscription sub) {
        ParkingSpot spot = sub.getSpot();
        Park park = spot.getSection().getFloor().getPark();

        return new SubscriptionResponseDTO(
                sub.getId(),
                sub.getStartDate(),
                toSpotResponseDTO(spot),
                park.getName()
        );
    }

}
>>>>>>> origin/develop
