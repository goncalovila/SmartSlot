package ua.ies.smartslot.service;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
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

    private final ParkRepository parkRepository;
    private final AlertRepository alertRepository;
    private final SpotRepository spotRepository;

    @Transactional
    public AlertDTO resolveAlert(Long parkId, Long alertId) {
        Alert alert = alertRepository.findByIdAndSpotSectionFloorParkId(alertId, parkId);
        if(alert == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerta não encontrado");
        }
        alert.setResolved(true);
        alertRepository.save(alert);

        return new AlertDTO(alertId, alert.getAlertTime(), alert.getAbusiveLicensePlate(), alert.isResolved(), alert.getSpot().getId());
    }

    // método a ser usado pelo message broker consumer para criar um Alert em casos de estacionamentos abusivos
    public AlertDTO createAlert(String abusiveLicensePlate, Long spotId){
        ParkingSpot spot= spotRepository.findById(spotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado"));

        if(spot.getState() != SpotState.BOOKED){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lugar não reservado");
        }

        Alert alert= new Alert(abusiveLicensePlate, spot);

        return new AlertDTO(alert.getId(), alert.getAlertTime(), abusiveLicensePlate, alert.isResolved(), alert.getSpot().getId());
    }

    public List<AlertDTO> getParkAlerts(Long parkId){
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Alert> alerts= alertRepository.findBySpotSectionFloorParkId(parkId);

        List<AlertDTO> alertsDTO= new ArrayList<>();
        for(Alert alert: alerts){
            alertsDTO.add(new AlertDTO(alert.getId(), alert.getAlertTime(), alert.getAbusiveLicensePlate(), alert.isResolved(), alert.getSpot().getId()));
        }

        return alertsDTO;
    }

    public List<AlertDTO> getParkActiveAlerts(Long parkId){
        parkRepository.findById(parkId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        List<Alert> alerts= alertRepository.findBySpotSectionFloorParkIdAndResolvedFalse(parkId);

        List<AlertDTO> alertsDTO= new ArrayList<>();
        for(Alert alert: alerts){
            alertsDTO.add(new AlertDTO(alert.getId(), alert.getAlertTime(), alert.getAbusiveLicensePlate(), alert.isResolved(), alert.getSpot().getId()));
        }

        return alertsDTO;
    }
}