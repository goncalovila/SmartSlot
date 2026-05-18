package ua.ies.smartslot.service;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
<<<<<<< HEAD

import org.springframework.http.HttpStatus;
=======
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
>>>>>>> origin/develop
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.AlertDTO;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.model.*;
import ua.ies.smartslot.repository.*;

@Service
@RequiredArgsConstructor
public class AbuseDetectionService {

<<<<<<< HEAD
    private final ParkRepository parkRepository;
    private final AlertRepository alertRepository;
    private final SpotRepository spotRepository;
=======
    private static final String MANAGER_ALERT_TOPIC_PREFIX = "/topic/alerts/manager/";

    private final ParkRepository parkRepository;
    private final AlertRepository alertRepository;
    private final SpotRepository spotRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final VehicleRepository vehicleRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;
>>>>>>> origin/develop

    @Transactional
    public AlertDTO resolveAlert(Long parkId, Long alertId) {
        Alert alert = alertRepository.findByIdAndSpotSectionFloorParkId(alertId, parkId);
        if(alert == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerta não encontrado");
        }
        alert.setResolved(true);
        alertRepository.save(alert);

<<<<<<< HEAD
        return new AlertDTO(alertId, alert.getAlertTime(), alert.getAbusiveLicensePlate(), alert.isResolved(), alert.getSpot().getId());
    }

    // método a ser usado pelo message broker consumer para criar um Alert em casos de estacionamentos abusivos
    public AlertDTO createAlert(String abusiveLicensePlate, Long spotId){
        ParkingSpot spot= spotRepository.findById(spotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado"));
=======
        AlertDTO alertDTO = toAlertDTO(alert);
        publishAlert(alertDTO, alert.getSpot());

        return alertDTO;
    }

    // método a ser usado pelo message broker consumer para criar um Alert em casos de estacionamentos abusivos
    @Transactional
    public AlertDTO createAlert(String abusiveLicensePlate, Long spotId){
        ParkingSpot spot= spotRepository.findById(spotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado"));
        String formattedPlate = formatLicensePlate(abusiveLicensePlate);
>>>>>>> origin/develop

        if(spot.getState() != SpotState.BOOKED){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lugar não reservado");
        }
<<<<<<< HEAD

        Alert alert= new Alert(abusiveLicensePlate, spot);

        return new AlertDTO(alert.getId(), alert.getAlertTime(), abusiveLicensePlate, alert.isResolved(), alert.getSpot().getId());
=======
        if(formattedPlate == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Matrícula inválida");
        }

        return createAlertForBookedSpot(formattedPlate, spot);
    }

    @Transactional
    public AlertDTO detectAbuseFromSensorEvent(Long spotId, boolean occupied, String licensePlate) {
        String formattedPlate = formatLicensePlate(licensePlate);
        if (!occupied || formattedPlate == null) {
            return null;
        }

        ParkingSpot spot = spotRepository.findById(spotId).orElse(null);
        if (spot == null || spot.getState() != SpotState.BOOKED) {
            return null;
        }

        Subscription subscription = subscriptionRepository.findBySpotId(spotId);
        if (subscription != null && isAuthorizedPlate(subscription, formattedPlate)) {
            return null;
        }

        return createAlertForBookedSpot(formattedPlate, spot);
    }

    private AlertDTO createAlertForBookedSpot(String abusiveLicensePlate, ParkingSpot spot) {
        Alert activeAlert = alertRepository.findFirstBySpotIdAndResolvedFalseOrderByAlertTimeDesc(spot.getId());
        if (activeAlert != null) {
            return toAlertDTO(activeAlert);
        }

        Alert alert = new Alert(abusiveLicensePlate, spot);
        alertRepository.save(alert);

        AlertDTO alertDTO = toAlertDTO(alert);
        publishAlert(alertDTO, spot);

        return alertDTO;
>>>>>>> origin/develop
    }

    public List<AlertDTO> getParkAlerts(Long parkId){
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Alert> alerts= alertRepository.findBySpotSectionFloorParkId(parkId);

        List<AlertDTO> alertsDTO= new ArrayList<>();
        for(Alert alert: alerts){
<<<<<<< HEAD
            alertsDTO.add(new AlertDTO(alert.getId(), alert.getAlertTime(), alert.getAbusiveLicensePlate(), alert.isResolved(), alert.getSpot().getId()));
=======
            alertsDTO.add(toAlertDTO(alert));
>>>>>>> origin/develop
        }

        return alertsDTO;
    }

    public List<AlertDTO> getParkActiveAlerts(Long parkId){
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Alert> alerts= alertRepository.findBySpotSectionFloorParkIdAndResolvedFalse(parkId);

        List<AlertDTO> alertsDTO= new ArrayList<>();
        for(Alert alert: alerts){
<<<<<<< HEAD
            alertsDTO.add(new AlertDTO(alert.getId(), alert.getAlertTime(), alert.getAbusiveLicensePlate(), alert.isResolved(), alert.getSpot().getId()));
=======
            alertsDTO.add(toAlertDTO(alert));
>>>>>>> origin/develop
        }

        return alertsDTO;
    }
<<<<<<< HEAD
}
=======

    private boolean isAuthorizedPlate(Subscription subscription, String licensePlate) {
        if (subscription.getUser() == null) {
            return false;
        }

        String expectedPlate = normalizeLicensePlate(licensePlate);

        return vehicleRepository.getVehiclesByUser(subscription.getUser().getId()).stream()
                .map(Vehicle::getLicensePlate)
                .map(this::normalizeLicensePlate)
                .anyMatch(expectedPlate::equals);
    }

    private String formatLicensePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) {
            return null;
        }

        return licensePlate.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeLicensePlate(String licensePlate) {
        if (licensePlate == null) {
            return "";
        }

        return licensePlate.replace(" ", "").trim().toUpperCase(Locale.ROOT);
    }

    private void publishAlert(AlertDTO alertDTO, ParkingSpot spot) {
        Long parkId = spot.getSection().getFloor().getPark().getId();
        simpMessagingTemplate.convertAndSend(MANAGER_ALERT_TOPIC_PREFIX + parkId, alertDTO);
    }

    private AlertDTO toAlertDTO(Alert alert) {
        ParkingSpot spot = alert.getSpot();
        Section section = spot.getSection();
        Floor floor = section.getFloor();

        return new AlertDTO(
                alert.getId(),
                alert.getAlertTime(),
                alert.getAbusiveLicensePlate(),
                alert.isResolved(),
                spot.getId(),
                spot.getName(),
                section.getName(),
                floor.getName()
        );
    }
}
>>>>>>> origin/develop
