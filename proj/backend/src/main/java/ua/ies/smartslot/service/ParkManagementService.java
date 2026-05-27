package ua.ies.smartslot.service;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.*;
import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.enums.Visibility;
import ua.ies.smartslot.exception.ResourceNotFoundException;
import ua.ies.smartslot.model.Floor;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.model.Section;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.publisher.ParkingStructureEventPublisher;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SectionRepository;
import ua.ies.smartslot.repository.SpotRepository;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.repository.FloorRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ParkManagementService {
    private final ParkRepository parkRepository;
    private final SpotRepository spotRepository;
    private final SectionRepository sectionRepository;
    private final FloorRepository floorRepository;
    private final UserService userService;
    private final UserRepository userRepository;
    private final ParkingStructureEventPublisher parkingStructureEventPublisher;

    @Transactional
    public void savePark(CreateParkDTO parkDTO, User manager) {
        validateParkStructureNames(parkDTO);

        Park park = Park.builder()
                .name(parkDTO.getName())
                .address(parkDTO.getAddress())
                .openTime(parkDTO.getOpenTime())
                .closureTime(parkDTO.getClosureTime())
                .subscriptionValue(parkDTO.getSubscriptionValue())
                .visibility(parkDTO.getVisibility())
                .manager(manager)
                .build();

        for (CreateFloorDTO floorDTO : parkDTO.getFloors()) {
            Floor floor = buildFloor(floorDTO, park);

            park.addFloor(floor);
        }

        manager.setPark(park);
        userRepository.save(manager);
        
        parkRepository.save(park);

        publishFullStructureChangedAfterCommit();
    }

    private static String normalizeName(String name) {
        return name.trim().toLowerCase();
    }

    private static Floor buildFloor(CreateFloorDTO floorDTO, Park park) {
        validateFloorDTO(floorDTO);

        Floor floor = new Floor(floorDTO.getName().trim(), park);

        for (CreateSectionDTO sectionDTO : floorDTO.getSections()) {
            floor.addSection(buildSection(sectionDTO, floor));
        }

        return floor;
    }

    private static Section buildSection(CreateSectionDTO sectionDTO, Floor floor) {
        validateSectionDTO(sectionDTO);

        Section section = new Section(sectionDTO.getName().trim(), floor);

        for (CreateParkingSpotDTO spotDTO : sectionDTO.getSpots()) {
            section.addSpot(
                    new ParkingSpot(spotDTO.getName(), spotDTO.getType(), section, spotDTO.isBookable()));
        }

        return section;
    }

    private static void validateFloorDTO(CreateFloorDTO floorDTO) {
        if (floorDTO == null || floorDTO.getName() == null || floorDTO.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome do piso é obrigatório");
        }

        if (floorDTO.getSections() == null || floorDTO.getSections().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O piso deve ter pelo menos uma secção");
        }
    }

    private static void validateSectionDTO(CreateSectionDTO sectionDTO) {
        if (sectionDTO == null || sectionDTO.getName() == null || sectionDTO.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome da secção é obrigatório");
        }

        if (sectionDTO.getSpots() == null || sectionDTO.getSpots().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A secção deve ter pelo menos um lugar");
        }
    }

    private static void validateParkStructureNames(CreateParkDTO parkDTO) {
        if (parkDTO == null || parkDTO.getFloors() == null) {
            return;
        }

        Set<String> floorNames = new HashSet<>();
        for (CreateFloorDTO floorDTO : parkDTO.getFloors()) {
            validateFloorDTO(floorDTO);
            validateUniqueName(floorNames, floorDTO.getName(), "Já existe um piso com esse nome neste parque");
            validateSectionNamesInNewFloor(floorDTO.getSections());
        }
    }

    private static void validateSectionNamesInNewFloor(List<CreateSectionDTO> sections) {
        Set<String> sectionNames = new HashSet<>();

        for (CreateSectionDTO sectionDTO : sections) {
            validateSectionDTO(sectionDTO);
            validateUniqueName(sectionNames, sectionDTO.getName(), "Já existe uma secção com esse nome neste piso");
        }
    }

    private static void validateUniqueName(Set<String> names, String name, String message) {
        String normalizedName = normalizeName(name);

        if (!names.add(normalizedName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    public Park getParkByManagerId(Long managerId) {
        return parkRepository.findByManagerId(managerId);
    }

    public List<FloorSelectDTO> getParkFloors(Long parkId) {
        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResourceNotFoundException("No park found with id " + parkId));

        List<Floor> floors = park.getFloors();

        List<FloorSelectDTO> floorSelectDTOs = new ArrayList<>();
        for (Floor floor : floors) {
            floorSelectDTOs.add(new FloorSelectDTO(floor.getName(), floor.getId()));
        }

        return floorSelectDTOs;
    }

    // returns details of all spots in that floor
    private List<SpotDetailsDTO> getParkFloorSpotsDetails(Long floorId) {
        return spotRepository.findSpotsByFloorIdOrdered(floorId)
                .stream()
                .map(spot -> new SpotDetailsDTO(
                        spot.getId(),
                        spot.getName(),
                        spot.getLicensePlate(),
                        spot.isOccupied(),
                        spot.isBookable(),
                        spot.getState(),
                        spot.getType()))
                .toList();
    }

    public List<SpotDetailsDTO> getParkFloorSpotsDetailsForManager(Long floorId, Long parkId) {
        Floor floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Floor not found"));

        // check is floor belongs to manager's park
        if (!floorRepository.existsByIdAndParkId(floorId, parkId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Floor does not belong to your park");
        }

        return getParkFloorSpotsDetails(floorId);
    }
     
    public List<ParkResponseDTO> getAllParksDTO() {
        return parkRepository.findAll().stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ParkResponseDTO updatePark(Long id, UpdateParkDTO dto) {
        Park park = parkRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));
        
        if (dto.getName() != null) {
            park.setName(dto.getName());
        }

        if (dto.getAddress() != null) {
            park.setAddress(dto.getAddress());
        }

        if (dto.getOpenTime() != null) {
            park.setOpenTime(dto.getOpenTime());
        }

        if (dto.getClosureTime() != null) {
            park.setClosureTime(dto.getClosureTime());
        }

        if (dto.getSubscriptionValue() != null) {
            park.setSubscriptionValue(dto.getSubscriptionValue());
        }

        if (dto.getVisibility() != null) {
            park.setVisibility(dto.getVisibility());
        }

        parkRepository.save(park);
        publishStructureChangedAfterCommit(park.getId());
        return new ParkResponseDTO(park.getId(), park.getName(), park.getAddress(), park.getOpenTime(), park.getClosureTime(), park.getManager().getEmail(), park.getSubscriptionValue(), park.getVisibility());
    }

    @Transactional
    public void deletePark(Long id) {
        Park park = parkRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));
        Long manager_id= park.getManager().getId();
        parkRepository.deleteById(id);
        userService.deleteUser(manager_id);
        publishFullStructureChangedAfterCommit();
    }

    @Transactional(readOnly = true)
    public ParkFullInfoDTO getParkFullInfo(Long managerId){
        User manager= userRepository.findById(managerId).orElseThrow(() ->  new ResponseStatusException(HttpStatus.NOT_FOUND, "Gestor não encontrado"));
        Park park= manager.getPark();
        
        List<Floor> floors= park.getFloors();
        List<FloorFullInfoDTO> floorsDTO= new ArrayList<>();

        for(Floor floor: floors){
            List<Section> sections= floor.getSections();
            int numSpotsFloor= 0;
            List<SectionFullInfoDTO> sectionsDTO= new ArrayList<>();
            for(Section section: sections){
                Map<String, Integer> spotsPerTypeAndBookable = new HashMap<>();
                int numSpotsSection = 0;

                for (ParkingSpot spot : section.getSpots()) {
                    String type = spot.getType().name();

                    spotsPerTypeAndBookable.put(
                            type,
                            spotsPerTypeAndBookable.getOrDefault(type, 0) + 1
                    );

                    if (spot.isBookable()) {
                        spotsPerTypeAndBookable.put(
                                "BOOKABLE",
                                spotsPerTypeAndBookable.getOrDefault("BOOKABLE", 0) + 1
                        );
                    }

                    numSpotsSection++;
                }
                sectionsDTO.add(new SectionFullInfoDTO(section.getId(), section.getName(), numSpotsSection, spotsPerTypeAndBookable));

                numSpotsFloor += numSpotsSection;
            }
            floorsDTO.add(new FloorFullInfoDTO(floor.getId(), floor.getName(), numSpotsFloor, sectionsDTO));
        }

        return new ParkFullInfoDTO(park.getId(), park.getName(), park.getAddress(), park.getOpenTime(), park.getClosureTime(), park.getSubscriptionValue(), park.getVisibility(), floorsDTO);
    }

    //Gestão de Pisos
    @Transactional
    public FloorResponseDTO addFloorToPark(Long parkId, CreateFloorDTO dto) {
        validateFloorDTO(dto);
        Park park = parkRepository.findById(parkId).orElseThrow(() ->  new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));
        validateNewFloorName(park, dto.getName());
        validateSectionNamesInNewFloor(dto.getSections());
        Floor floor = buildFloor(dto, park);
        park.addFloor(floor);
        publishStructureChangedAfterCommit(parkId);
        return convertFloorToDto(floorRepository.save(floor));
    }

    @Transactional
    public FloorResponseDTO updateFloor(Long parkId, Long id, UpdateFloorDTO floorDTO) {
        if (floorDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome do piso é obrigatório");
        }

        Floor floor = floorRepository.findByIdAndParkId(id, parkId);
        if(floor == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Piso não encontrado");
        }
        validateUpdatedFloorName(floor.getPark(), id, floorDTO.getName());
        floor.setName(floorDTO.getName().trim());
        publishStructureChangedAfterCommit(parkId);
        return convertFloorToDto(floorRepository.save(floor));
    }

    @Transactional
    public void deleteFloor(Long parkId, Long id) {
        Floor floor = floorRepository.findByIdAndParkId(id, parkId);
        if(floor == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Piso não encontrado");
        }
        floorRepository.deleteById(id);
        publishStructureChangedAfterCommit(parkId);
    }

    //Gestão de Secções
    @Transactional
    public SectionResponseDTO addSectionToFloor(Long parkId, Long floorId, CreateSectionDTO dto) {
        validateSectionDTO(dto);
        Floor floor = floorRepository.findByIdAndParkId(floorId, parkId);
        if(floor == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Piso não encontrado");
        }
        validateNewSectionName(floor, dto.getName());
        Section section = buildSection(dto, floor);
        floor.addSection(section);
        publishStructureChangedAfterCommit(parkId);
        return convertSectionToDto(sectionRepository.save(section));
    }

    @Transactional
    public SectionResponseDTO updateSection(Long parkId, Long id, UpdateSectionDTO sectionDTO) {
        if (sectionDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome da secção é obrigatório");
        }

        Section section = sectionRepository.findByIdAndFloorParkId(id, parkId);
        if(section == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secção não encontrado");
        }
        validateUpdatedSectionName(section.getFloor(), id, sectionDTO.getName());

        String oldName = section.getName();
        String newName = sectionDTO.getName().trim();

        section.setName(newName);
        renameSectionSpots(section, oldName, newName);

        publishStructureChangedAfterCommit(parkId);

        return convertSectionToDto(sectionRepository.save(section));
    }

    @Transactional
    public void deleteSection(Long parkId, Long id) {
        Section section = sectionRepository.findByIdAndFloorParkId(id, parkId);
        if(section == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secção não encontrado");
        }
        sectionRepository.deleteById(id);
        publishStructureChangedAfterCommit(parkId);
    }

    //Gestão de Lugares
    @Transactional
    public List<SpotResponseDTO> addSpotToSection(Long parkId, Long sectionId, List<CreateParkingSpotDTO> dto) {
        Section section = sectionRepository.findByIdAndFloorParkId(sectionId, parkId);
        if(section == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secção não encontrado");
        }
        if(dto == null || dto.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deve adicionar pelo menos um lugar");
        }
        List<SpotResponseDTO> spotsCreated= new ArrayList<>();
        for(CreateParkingSpotDTO spotDTO: dto){
            ParkingSpot spot = new ParkingSpot(spotDTO.getName(), spotDTO.getType(), section, spotDTO.isBookable());
            section.addSpot(spot);
            spotsCreated.add(convertSpotToDto(spotRepository.save(spot)));
        }
        publishStructureChangedAfterCommit(parkId);
        return spotsCreated;
    }

    @Transactional
    public void deleteSpot(Long parkId, Long id) {
        ParkingSpot spot= spotRepository.findByIdAndSectionFloorParkId(id, parkId);
        if(spot == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado");
        }
        spotRepository.deleteById(id);
        publishStructureChangedAfterCommit(parkId);
    }

    public VisibilityResponseDTO updateVisibility(Long parkId, VisibilityRequestDTO request){
        Park park = parkRepository.findById(parkId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));

        park.setVisibility(request.visibility());

        parkRepository.save(park);

        return new VisibilityResponseDTO(parkId, park.getVisibility());
    }

    @Transactional
    public void authorizeClient(Long parkId, String clientEmail) {


        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque nao encontrado com id: " + parkId));

        if(park.getVisibility() != Visibility.PRIVATE){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível adicionar acesso a parques públicos");
        }

        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado com email: " + clientEmail));

        if(client.getRole() != Role.CLIENT){
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado com email: " + clientEmail);
        }

        park.addAuthorizedClient(client);
        parkRepository.save(park);

    }

    @Transactional
    public void removeAuthorizedClient(Long parkId, Long clientId) {

        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque nao encontrado com id: " + parkId));

        if(park.getVisibility() != Visibility.PRIVATE){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível remover acesso a parques públicos");
        }

        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado com id: " + clientId));

        if(client.getRole() != Role.CLIENT){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Utilizador não é um Cliente");
        }

        park.removeAuthorizedClient(client);

        parkRepository.save(park);
    }

    public List<AuthorizedClientDTO> getAuthorizedClients(Long parkId) {
        Park park = parkRepository.findById(parkId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque nao encontrado com id: " + parkId));

        if(park.getVisibility() != Visibility.PRIVATE){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parques públicos não têm clientes autorizados");
        }

        return park.getAuthorizedClients().stream()
                .map(c -> new AuthorizedClientDTO(c.getId(), c.getName(), c.getEmail()))
                .collect(Collectors.toList());
    }

    public List<OccupancySummaryDTO> getAccessibleParks(Long clientId, SpotType type){
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado com id: " + clientId));

        if(client.getRole() != Role.CLIENT){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Utilizador não é um Cliente");
        }

        return client.getAuthorizedParks().stream()
                .map(park -> {
                    OccupancySummaryDTO dto = new OccupancySummaryDTO();

                    dto.setId(park.getId());
                    dto.setName(park.getName());
                    dto.setAddress(park.getAddress());

                    if (type == null) {
                        dto.setActiveCount(spotRepository.countByParkIdAndState(park.getId(), SpotState.ACTIVE));
                        dto.setOccupiedCount(spotRepository.countOccupiedByParkId(park.getId()));
                    } else {
                        dto.setActiveCount(spotRepository.countByParkIdAndTypeAndState(park.getId(), type, SpotState.ACTIVE));
                        dto.setOccupiedCount(spotRepository.countOccupiedByParkIdAndType(park.getId(), type));
                    }

                    return dto;
                }).filter(dto -> dto.getActiveCount() > 0).toList();
    }

    private void publishStructureChangedAfterCommit(Long parkId) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        parkingStructureEventPublisher.publishStructureChanged(parkId);
                    }
                }
        );
    }

    private void publishFullStructureChangedAfterCommit() {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        parkingStructureEventPublisher.publishStructureChanged();
                    }
                }
        );
    }


    private void validateNewFloorName(Park park, String name) {
        validateRequiredName(name, "O nome do piso é obrigatório");

        boolean alreadyExists = park.getFloors().stream()
                .anyMatch(floor -> normalizeName(floor.getName()).equals(normalizeName(name)));

        if (alreadyExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe um piso com esse nome neste parque");
        }
    }

    private void validateUpdatedFloorName(Park park, Long floorId, String name) {
        validateRequiredName(name, "O nome do piso é obrigatório");

        boolean alreadyExists = park.getFloors().stream()
                .anyMatch(floor -> !floor.getId().equals(floorId)
                        && normalizeName(floor.getName()).equals(normalizeName(name)));

        if (alreadyExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe um piso com esse nome neste parque");
        }
    }

    private void validateNewSectionName(Floor floor, String name) {
        validateRequiredName(name, "O nome da secção é obrigatório");

        boolean alreadyExists = floor.getSections().stream()
                .anyMatch(section -> normalizeName(section.getName()).equals(normalizeName(name)));

        if (alreadyExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe uma secção com esse nome neste piso");
        }
    }

    private void validateUpdatedSectionName(Floor floor, Long sectionId, String name) {
        validateRequiredName(name, "O nome da secção é obrigatório");

        boolean alreadyExists = floor.getSections().stream()
                .anyMatch(section -> !section.getId().equals(sectionId)
                        && normalizeName(section.getName()).equals(normalizeName(name)));

        if (alreadyExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe uma secção com esse nome neste piso");
        }
    }

    private void validateRequiredName(String name, String message) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private void renameSectionSpots(Section section, String oldSectionName, String newSectionName) {
        String oldPrefix = getSpotPrefixFromSectionName(oldSectionName);
        String newPrefix = getSpotPrefixFromSectionName(newSectionName);

        for (ParkingSpot spot : section.getSpots()) {
            String currentName = spot.getName();

            if (startsWithSpotPrefix(currentName, oldSectionName)) {
                spot.setName(newSectionName + currentName.substring(oldSectionName.length()));
            } else if (startsWithSpotPrefix(currentName, oldPrefix)) {
                spot.setName(newPrefix + currentName.substring(oldPrefix.length()));
            }
        }
    }

    private boolean startsWithSpotPrefix(String spotName, String prefix) {
        if (!spotName.startsWith(prefix)) {
            return false;
        }

        if (spotName.length() == prefix.length()) {
            return true;
        }

        char nextCharacter = spotName.charAt(prefix.length());

        return Character.isDigit(nextCharacter) || !Character.isLetterOrDigit(nextCharacter);
    }

    private String getSpotPrefixFromSectionName(String sectionName) {
        String trimmedName = sectionName.trim();
        int lastSpace = trimmedName.lastIndexOf(' ');

        if (lastSpace == -1) {
            return trimmedName;
        }

        return trimmedName.substring(lastSpace + 1);
    }

    private ParkResponseDTO convertToResponseDto(Park park) {
        return new ParkResponseDTO(park.getId(), 
                                park.getName(), 
                                park.getAddress(), 
                                park.getOpenTime(), 
                                park.getClosureTime(), 
                                park.getManager().getEmail(), 
                                park.getSubscriptionValue(),
                                park.getVisibility());   
    }

    private FloorResponseDTO convertFloorToDto(Floor f) {
        FloorResponseDTO res = new FloorResponseDTO();
        res.setId(f.getId());
        res.setName(f.getName());
        if (f.getSections() != null) {
            res.setSections(f.getSections().stream().map(this::convertSectionToDto).collect(Collectors.toList()));
        }
        return res;
    }

    private SectionResponseDTO convertSectionToDto(Section s) {
        SectionResponseDTO res = new SectionResponseDTO();
        res.setId(s.getId());
        res.setName(s.getName());
        if (s.getSpots() != null) {
            res.setSpots(s.getSpots().stream().map(this::convertSpotToDto).collect(Collectors.toList()));
        }
        return res;
    }

    private SpotResponseDTO convertSpotToDto(ParkingSpot sp) {
        SpotResponseDTO res = new SpotResponseDTO();
        res.setId(sp.getId());
        res.setName(sp.getName());
        res.setType(sp.getType());
        return res;
    }
}
