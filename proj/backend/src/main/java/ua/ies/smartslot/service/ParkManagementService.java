package ua.ies.smartslot.service;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.*;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.Visibility;
>>>>>>> origin/develop
import ua.ies.smartslot.exception.ResourceNotFoundException;
import ua.ies.smartslot.model.Floor;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.model.Section;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SectionRepository;
import ua.ies.smartslot.repository.SpotRepository;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.repository.FloorRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    public void savePark(CreateParkDTO parkDTO, User manager) {
        Park park = Park.builder()
                .name(parkDTO.getName())
                .address(parkDTO.getAddress())
                .openTime(parkDTO.getOpenTime())
                .closureTime(parkDTO.getClosureTime())
                .subscriptionValue(parkDTO.getSubscriptionValue())
<<<<<<< HEAD
=======
                .visibility(parkDTO.getVisibility())
>>>>>>> origin/develop
                .manager(manager)
                .build();

        for (CreateFloorDTO floorDTO : parkDTO.getFloors()) {
            Floor floor = buildFloor(floorDTO, park);

            park.addFloor(floor);
        }

        manager.setPark(park);
        userRepository.save(manager);
        
        parkRepository.save(park);
    }

    private static Floor buildFloor(CreateFloorDTO floorDTO, Park park) {
<<<<<<< HEAD
=======
        validateFloorDTO(floorDTO);

>>>>>>> origin/develop
        Floor floor = new Floor(floorDTO.getName(), park);

        for (CreateSectionDTO sectionDTO : floorDTO.getSections()) {
            floor.addSection(buildSection(sectionDTO, floor));
        }

        return floor;
    }

    private static Section buildSection(CreateSectionDTO sectionDTO, Floor floor) {
<<<<<<< HEAD
=======
        validateSectionDTO(sectionDTO);

>>>>>>> origin/develop
        Section section = new Section(sectionDTO.getName(), floor);

        for (CreateParkingSpotDTO spotDTO : sectionDTO.getSpots()) {
            section.addSpot(
                    new ParkingSpot(spotDTO.getName(), spotDTO.getType(), section, spotDTO.isBookable()));
        }

        return section;
    }

<<<<<<< HEAD
=======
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

>>>>>>> origin/develop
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
<<<<<<< HEAD
        return spotRepository.findBySection_FloorId(floorId)
                .stream()
                .map(spot -> new SpotDetailsDTO(
                        spot.getName(),
                        spot.getLicensePlate(),
                        spot.isOccupied(),
=======
        return spotRepository.findSpotsByFloorIdOrdered(floorId)
                .stream()
                .map(spot -> new SpotDetailsDTO(
                        spot.getId(),
                        spot.getName(),
                        spot.getLicensePlate(),
                        spot.isOccupied(),
                        spot.isBookable(),
>>>>>>> origin/develop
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
<<<<<<< HEAD
        park.setName(dto.getName());
        park.setAddress(dto.getAddress());
        park.setOpenTime(dto.getOpenTime());
        park.setClosureTime(dto.getClosureTime());
        park.setSubscriptionValue(dto.getSubscriptionValue());
        parkRepository.save(park);
        return new ParkResponseDTO(park.getId(), park.getName(), park.getAddress(), park.getOpenTime(), park.getClosureTime(), park.getManager().getEmail(), park.getSubscriptionValue());
=======
        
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
        return new ParkResponseDTO(park.getId(), park.getName(), park.getAddress(), park.getOpenTime(), park.getClosureTime(), park.getManager().getEmail(), park.getSubscriptionValue(), park.getVisibility());
>>>>>>> origin/develop
    }

    @Transactional
    public void deletePark(Long id) {
        Park park = parkRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));
        Long manager_id= park.getManager().getId();
        parkRepository.deleteById(id);
        userService.deleteUser(manager_id);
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

<<<<<<< HEAD
        return new ParkFullInfoDTO(park.getId(), park.getName(), park.getAddress(), park.getOpenTime(), park.getClosureTime(), park.getSubscriptionValue(), floorsDTO);
=======
        return new ParkFullInfoDTO(park.getId(), park.getName(), park.getAddress(), park.getOpenTime(), park.getClosureTime(), park.getSubscriptionValue(), park.getVisibility(), floorsDTO);
>>>>>>> origin/develop
    }

    //Gestão de Pisos
    @Transactional
    public FloorResponseDTO addFloorToPark(Long parkId, CreateFloorDTO dto) {
        Park park = parkRepository.findById(parkId).orElseThrow(() ->  new ResponseStatusException(HttpStatus.NOT_FOUND, "Parque não encontrado"));
        Floor floor = buildFloor(dto, park);
        park.addFloor(floor);
        return convertFloorToDto(floorRepository.save(floor));
    }

    @Transactional
    public FloorResponseDTO updateFloor(Long parkId, Long id, UpdateFloorDTO floorDTO) {
        Floor floor = floorRepository.findByIdAndParkId(id, parkId);
        if(floor == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Piso não encontrado");
        }
        floor.setName(floorDTO.getName());
        return convertFloorToDto(floorRepository.save(floor));
    }

    @Transactional
    public void deleteFloor(Long parkId, Long id) {
        Floor floor = floorRepository.findByIdAndParkId(id, parkId);
        if(floor == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Piso não encontrado");
        }

        floorRepository.deleteById(id);
    }

    //Gestão de Secções
    @Transactional
    public SectionResponseDTO addSectionToFloor(Long parkId, Long floorId, CreateSectionDTO dto) {
        Floor floor = floorRepository.findByIdAndParkId(floorId, parkId);
        if(floor == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Piso não encontrado");
        }
        Section section = buildSection(dto, floor);
        floor.addSection(section);
        return convertSectionToDto(sectionRepository.save(section));
    }

    @Transactional
    public SectionResponseDTO updateSection(Long parkId, Long id, UpdateSectionDTO sectionDTO) {
        Section section = sectionRepository.findByIdAndFloorParkId(id, parkId);
        if(section == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secção não encontrado");
        }
        section.setName(sectionDTO.getName());
        return convertSectionToDto(sectionRepository.save(section));
    }

    @Transactional
    public void deleteSection(Long parkId, Long id) {
        Section section = sectionRepository.findByIdAndFloorParkId(id, parkId);
        if(section == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secção não encontrado");
        }
        sectionRepository.deleteById(id);
    }

    //Gestão de Lugares
    @Transactional
    public List<SpotResponseDTO> addSpotToSection(Long parkId, Long sectionId, List<CreateParkingSpotDTO> dto) {
        Section section = sectionRepository.findByIdAndFloorParkId(sectionId, parkId);
        if(section == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secção não encontrado");
        }
<<<<<<< HEAD
=======
        if(dto == null || dto.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deve adicionar pelo menos um lugar");
        }
>>>>>>> origin/develop
        List<SpotResponseDTO> spotsCreated= new ArrayList<>();
        for(CreateParkingSpotDTO spotDTO: dto){
            ParkingSpot spot = new ParkingSpot(spotDTO.getName(), spotDTO.getType(), section, spotDTO.isBookable());
            section.addSpot(spot);
            spotsCreated.add(convertSpotToDto(spotRepository.save(spot)));
        }
        return spotsCreated;
    }

    @Transactional
    public void deleteSpot(Long parkId, Long id) {
        ParkingSpot spot= spotRepository.findByIdAndSectionFloorParkId(id, parkId);
        if(spot == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lugar não encontrado");
        }
        spotRepository.deleteById(id);
    }

<<<<<<< HEAD
=======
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
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Utilizador não é um Cliente");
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

    public List<OccupancySummaryDTO> getAccessibleParks(Long clientId){
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado com id: " + clientId));

        if(client.getRole() != Role.CLIENT){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Utilizador não é um Cliente");
        }

        return client.getAuthorizedParks().stream()
                // map each Park in the stream to a corresponding ParkSummaryDTO
                .map(park -> {
                    OccupancySummaryDTO dto = new OccupancySummaryDTO();

                    dto.setId(park.getId());
                    dto.setName(park.getName());
                    dto.setAddress(park.getAddress());

                    dto.setActiveCount(spotRepository.countByParkIdAndState(park.getId(), SpotState.ACTIVE));
                    dto.setOccupiedCount(spotRepository.countOccupiedByParkId(park.getId()));

                    return dto;
                    // this makes so parks with zero spots of that type aren't displayed
                }).filter(dto -> dto.getActiveCount() > 0).toList();
    }

>>>>>>> origin/develop
    // Conversores para DTOs

    private ParkResponseDTO convertToResponseDto(Park park) {
        return new ParkResponseDTO(park.getId(), 
                                park.getName(), 
                                park.getAddress(), 
                                park.getOpenTime(), 
                                park.getClosureTime(), 
                                park.getManager().getEmail(), 
<<<<<<< HEAD
                                park.getSubscriptionValue());   
=======
                                park.getSubscriptionValue(),
                                park.getVisibility());   
>>>>>>> origin/develop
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
