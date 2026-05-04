package ua.ies.smartslot.service;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.SpotResponseDTO;
import ua.ies.smartslot.dto.SubscriptionResponseDTO;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.model.*;
import ua.ies.smartslot.repository.*;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;
    private final UserRepository userRepository;

    @Transactional
    public SubscriptionResponseDTO subscribe(Long userId, Long spotId) {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        ParkingSpot spot = spotRepository.findById(spotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado"));

        Park park= spot.getSection().getFloor().getPark();
        if(park.getSubscriptionValue() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este parque não disponibiliza subscrição mensal");
        }
        if (subscriptionRepository.findByUserIdAndSpotId(userId, spotId) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O utilizador já tem uma reserva para esse lugar");
        }else if(!spot.isBookable() || spot.getState() == SpotState.BOOKED || spot.getState() == SpotState.INACTIVE){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O lugar não está disponível para reserva.");
        }

        spot.setState(SpotState.BOOKED);

        Subscription sub= new Subscription(user, spot);

        subscriptionRepository.save(sub);

        return new SubscriptionResponseDTO(sub.getId(), sub.getStartDate(), new SpotResponseDTO(sub.getSpot().getId(), sub.getSpot().getName(), sub.getSpot().getType()));
    }

    public List<SubscriptionResponseDTO> getClientSubscription(Long userId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        List<Subscription> subscriptions= subscriptionRepository.findByUserId(userId);
        List<SubscriptionResponseDTO> subscriptionsDTOs= new ArrayList<>();
        for(Subscription sub: subscriptions){
            subscriptionsDTOs.add(new SubscriptionResponseDTO(sub.getId(), sub.getStartDate(), new SpotResponseDTO(sub.getSpot().getId(), sub.getSpot().getName(), sub.getSpot().getType())));
        }
        return subscriptionsDTOs;
    }

    public List<SubscriptionResponseDTO> getParkSubscription(Long parkId) {
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Subscription> subscriptions= subscriptionRepository.findBySpotSectionFloorParkId(parkId);
        List<SubscriptionResponseDTO> subscriptionsDTOs= new ArrayList<>();
        for(Subscription sub: subscriptions){
            subscriptionsDTOs.add(new SubscriptionResponseDTO(sub.getId(), sub.getStartDate(), new SpotResponseDTO(sub.getSpot().getId(), sub.getSpot().getName(), sub.getSpot().getType())));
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

    private void cancelSubscription(Subscription sub) {
        sub.getSpot().setState(SpotState.ACTIVE);
        subscriptionRepository.delete(sub);
    }

}