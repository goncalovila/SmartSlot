package ua.ies.smartslot.config;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import ua.ies.smartslot.model.Subscription;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ua.ies.smartslot.enums.InviteStatus;
import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.model.Alert;
import ua.ies.smartslot.model.Floor;
import ua.ies.smartslot.model.Invite;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.model.Section;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.model.Vehicle;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.UserRepository;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.mock-data", havingValue = "true")
public class MockDataInitializer implements CommandLineRunner {

    private final ParkRepository parkRepository;
    private final UserRepository userRepository;
    private final OccupancyReadingRepository occupancyReadingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (parkRepository.count() > 0 || occupancyReadingRepository.count() > 0) {
            return;
        }

        User managerNorth = createUser("Gestor Norte", "manager.north@smartslot.local", "manager123", Role.MANAGER);
        User managerCenter = createUser("Gestor Centro", "manager.center@smartslot.local", "manager123", Role.MANAGER);
        User clientDemo= createUser("Cliente Demo", "client.demo@smartslot.local", "client123", Role.CLIENT);
        Vehicle v1 = new Vehicle("44-DD-44", clientDemo);
        Vehicle v2 = new Vehicle("55-EE-55", clientDemo);
        createUser("Admin Demo", "admin@smartslot.local", "admin123", Role.ADMIN);

        Invite pendingInvite = new Invite("TOKEN-PENDING-123", InviteStatus.PENDING);
        pendingInvite.setUser(managerNorth);

        Invite acceptedInvite = new Invite("TOKEN-ACCEPTED-123", InviteStatus.ACCEPTED);
        acceptedInvite.setUser(managerCenter);

        Invite expiredInvite = new Invite("TOKEN-EXPIRED-123", InviteStatus.EXPIRED);
        expiredInvite.setUser(null);
        expiredInvite.setExpireDate(LocalDateTime.now().minusDays(1));

        Park parkNorth = createParkWithStructure(
                "Parque Glicinias",
                "Aveiro Norte",
                managerNorth,
                "Piso 0",
                "Setor A",
                "Setor B");

        Park parkCenter = createParkWithStructure(
                "Parque Forum",
                "Aveiro Centro",
                managerCenter,
                "Piso -1",
                "Setor C",
                "Setor D");

        parkRepository.save(parkNorth);
        parkRepository.save(parkCenter);

        Subscription sub = createSubscription(clientDemo, parkNorth, parkNorth.getFloors().get(0).getSections().get(0).getSpots().get(1));

        Alert a1 = new Alert("99-ZZ-99", parkNorth.getFloors().get(0).getSections().get(0).getSpots().get(1));
        a1.setResolved(false);

        Alert a2 = new Alert("88-YY-88", parkCenter.getFloors().get(0).getSections().get(0).getSpots().get(2));
        a2.setResolved(true);

        List<ParkingSpot> allSpots = new ArrayList<>();
        allSpots.addAll(flattenSpots(parkNorth));
        allSpots.addAll(flattenSpots(parkCenter));

        seedOccupancyHistory(allSpots);
    }

    private User createUser(String name, String email, String rawPassword, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        return userRepository.save(user);
    }

    private Park createParkWithStructure(String parkName,
            String address,
            User manager,
            String floorName,
            String sectionAName,
            String sectionBName) {
        Park park = Park.builder()
                .name(parkName)
                .address(address)
                .openTime(LocalTime.of(7, 0))
                .closureTime(LocalTime.of(23, 0))
                .subscriptionValue(30.0)
                .manager(manager)
                .build();

        manager.setPark(park);

        Floor floor = new Floor(floorName, park);
        park.addFloor(floor);

        Section sectionA = new Section(sectionAName, floor);
        Section sectionB = new Section(sectionBName, floor);
        floor.addSection(sectionA);
        floor.addSection(sectionB);

        sectionA.addSpot(createSpot("A-01", SpotType.STANDARD, true, SpotState.ACTIVE, true, "11-AA-11", sectionA));
        sectionA.addSpot(createSpot("A-02", SpotType.STANDARD, true, SpotState.ACTIVE, false, null, sectionA));
        sectionA.addSpot(createSpot("A-03", SpotType.ELECTRIC, true, SpotState.ACTIVE, true, "22-BB-22", sectionA));
        sectionA.addSpot(createSpot("A-04", SpotType.MOTO, false, SpotState.ACTIVE, false, null, sectionA));
        sectionA.addSpot(createSpot("A-05", SpotType.REDUCED_MOBILITY, false, SpotState.ACTIVE, false, null, sectionA));

        sectionB.addSpot(createSpot("B-01", SpotType.STANDARD, true, SpotState.BOOKED, false, null, sectionB));
        sectionB.addSpot(createSpot("B-02", SpotType.ELECTRIC, false, SpotState.INACTIVE, false, null, sectionB));
        sectionB.addSpot(
                createSpot("B-03", SpotType.REDUCED_MOBILITY, true, SpotState.ACTIVE, true, "33-CC-33", sectionB));
        sectionB.addSpot(createSpot("B-04", SpotType.MOTO, true, SpotState.ACTIVE, false, null, sectionB));
        sectionB.addSpot(createSpot("B-05", SpotType.STANDARD, true, SpotState.ACTIVE, false, null, sectionB));

        return park;
    }

    private Subscription createSubscription(User user, Park park, ParkingSpot parkingSpot){
        return new Subscription(user, parkingSpot);
    }

    private ParkingSpot createSpot(String name,
            SpotType type,
            boolean bookable,
            SpotState state,
            boolean occupied,
            String licensePlate,
            Section section) {
        ParkingSpot spot = new ParkingSpot(name, type, section, bookable);
        spot.setState(state);
        spot.setOccupied(occupied);
        spot.setLicensePlate(licensePlate);
        return spot;
    }

    private List<ParkingSpot> flattenSpots(Park park) {
        return park.getFloors().stream()
                .flatMap(floor -> floor.getSections().stream())
                .flatMap(section -> section.getSpots().stream())
                .toList();
    }

    private void seedOccupancyHistory(List<ParkingSpot> spots) {
        Instant base = Instant.now().minus(3, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
        List<OccupancyEvent> events = new ArrayList<>();

        for (int i = 0; i < spots.size(); i++) {
            ParkingSpot spot = spots.get(i);
            boolean occupiedState = false;

            for (int hour = 0; hour <= 72; hour += 6) {
                occupiedState = ((hour / 6 + i) % 2 == 0);
                Instant instant = base.plus(hour, ChronoUnit.HOURS);
                String plate = occupiedState ? String.format("%02d-MK-%02d", i + 1, (hour / 6) + 10) : null;

                events.add(new OccupancyEvent(instant, spot.getId(), occupiedState, plate));
            }

            // Align the latest event with the current spot state used by live endpoints.
            events.add(new OccupancyEvent(
                    Instant.now().minus(5, ChronoUnit.MINUTES),
                    spot.getId(),
                    spot.isOccupied(),
                    spot.getLicensePlate()));
        }

        occupancyReadingRepository.saveAll(events);
    }
}
