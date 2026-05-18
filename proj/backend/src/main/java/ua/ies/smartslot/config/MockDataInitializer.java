package ua.ies.smartslot.config;

<<<<<<< HEAD
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import ua.ies.smartslot.model.Subscription;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
=======
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
>>>>>>> origin/develop
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ua.ies.smartslot.enums.InviteStatus;
import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
<<<<<<< HEAD
=======
import ua.ies.smartslot.enums.Visibility;
>>>>>>> origin/develop
import ua.ies.smartslot.model.Alert;
import ua.ies.smartslot.model.Floor;
import ua.ies.smartslot.model.Invite;
import ua.ies.smartslot.model.OccupancyEvent;
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.ParkingSpot;
import ua.ies.smartslot.model.Section;
<<<<<<< HEAD
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.model.Vehicle;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.UserRepository;
=======
import ua.ies.smartslot.model.Subscription;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.model.Vehicle;
import ua.ies.smartslot.repository.AlertRepository;
import ua.ies.smartslot.repository.InvitationRepository;
import ua.ies.smartslot.repository.OccupancyReadingRepository;
import ua.ies.smartslot.repository.ParkRepository;
import ua.ies.smartslot.repository.SubscriptionRepository;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.repository.VehicleRepository;
>>>>>>> origin/develop

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.mock-data", havingValue = "true")
public class MockDataInitializer implements CommandLineRunner {

    private final ParkRepository parkRepository;
    private final UserRepository userRepository;
    private final OccupancyReadingRepository occupancyReadingRepository;
<<<<<<< HEAD
    private final PasswordEncoder passwordEncoder;
=======
    private final VehicleRepository vehicleRepository;
    private final AlertRepository alertRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InvitationRepository invitationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    private static final ZoneId LISBON = ZoneId.of("Europe/Lisbon");
    private static final int HISTORY_DAYS = 30;
    private static final int INTERVAL_MINUTES = 30;

    // Park type constants used for occupancy probability profiles
    private static final int MALL = 0;
    private static final int OFFICE = 1;
    private static final int CITY = 2;

    private record SpotEntry(ParkingSpot spot, int parkType) {}
>>>>>>> origin/develop

    @Override
    @Transactional
    public void run(String... args) {
<<<<<<< HEAD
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

=======
        if (parkRepository.count() > 0 || occupancyReadingRepository.count() > 0) return;

        // ---- USERS ----
        User managerNorth  = createUser("Gestor Norte",    "manager.north@smartslot.local",  "manager123", Role.MANAGER);
        User managerCenter = createUser("Gestor Centro",   "manager.center@smartslot.local", "manager123", Role.MANAGER);
        User managerSouth  = createUser("Gestor Sul",      "manager.south@smartslot.local",  "manager123", Role.MANAGER);
        User clientDemo    = createUser("Cliente Demo",    "client.demo@smartslot.local",    "client123",  Role.CLIENT);
        User clientAna     = createUser("Ana Santos",      "ana.santos@smartslot.local",     "client123",  Role.CLIENT);
        User clientMiguel  = createUser("Miguel Ferreira", "miguel.ferreira@smartslot.local","client123",  Role.CLIENT);
        User clientSofia   = createUser("Sofia Costa",     "sofia.costa@smartslot.local",    "client123",  Role.CLIENT);
        createUser("Admin Demo", "admin@smartslot.local", "admin123", Role.ADMIN);

        // ---- VEHICLES ----
        vehicleRepository.saveAll(List.of(
            new Vehicle("44-DD-44", clientDemo),
            new Vehicle("55-EE-55", clientDemo),
            new Vehicle("12-AB-34", clientAna),
            new Vehicle("56-CD-78", clientAna),
            new Vehicle("99-EF-01", clientMiguel),
            new Vehicle("23-GH-45", clientSofia),
            new Vehicle("67-IJ-89", clientSofia)
        ));

        // ---- PARKS ----
        // Park 1: Shopping mall — 3 floors, 60 spots, PRIVATE
        Park parkGlicinias = buildPark(
            "Parque Glicinias", "Aveiro Norte",
            LocalTime.of(9, 0), LocalTime.of(23, 0), 50.0, managerNorth, Visibility.PRIVATE);
        addGliciniasFloors(parkGlicinias);

        // Park 2: University / Office — 2 floors, 40 spots, PUBLIC
        Park parkUA = buildPark(
            "Parque Universidade de Aveiro", "Campus Universitário, Aveiro",
            LocalTime.of(7, 0), LocalTime.of(22, 0), 25.0, managerCenter, Visibility.PUBLIC);
        addUAFloors(parkUA);

        // Park 3: City centre — 1 floor with 3 sections, 30 spots, PUBLIC
        Park parkRossio = buildPark(
            "Parque Rossio", "Rossio, Aveiro Centro",
            LocalTime.of(7, 0), LocalTime.of(22, 0), 20.0, managerSouth, Visibility.PUBLIC);
        addRossioFloors(parkRossio);

        parkRepository.save(parkGlicinias);
        parkRepository.save(parkUA);
        parkRepository.save(parkRossio);

        // Authorize selected clients on the private park
        parkGlicinias.addAuthorizedClient(clientDemo);
        parkGlicinias.addAuthorizedClient(clientAna);
        parkRepository.save(parkGlicinias);

        // ---- SUBSCRIPTIONS ----
        // Indices: (floorIdx, sectionIdx, spotIdx) — matched to BOOKED spots in floor builders
        ParkingSpot subSpot1 = getSpot(parkGlicinias, 0, 0, 1); // Piso -1, Setor A, A-02 → clientDemo
        ParkingSpot subSpot2 = getSpot(parkUA, 0, 0, 2);         // Piso 0,  Setor A, A-03 → clientAna
        ParkingSpot subSpot3 = getSpot(parkGlicinias, 1, 1, 0);  // Piso 0,  Setor D, D-01 → clientMiguel
        subscriptionRepository.saveAll(List.of(
            new Subscription(clientDemo, subSpot1),
            new Subscription(clientAna, subSpot2),
            new Subscription(clientMiguel, subSpot3)
        ));

        // ---- INVITES ----
        Invite pendingInvite = new Invite("TOKEN-PENDING-123", InviteStatus.PENDING);
        pendingInvite.setUser(managerNorth);

        Invite acceptedNorth = new Invite("TOKEN-ACCEPTED-123", InviteStatus.ACCEPTED);
        acceptedNorth.setUser(managerCenter);

        Invite acceptedSouth = new Invite("TOKEN-ACCEPTED-456", InviteStatus.ACCEPTED);
        acceptedSouth.setUser(managerSouth);

        Invite expiredInvite = new Invite("TOKEN-EXPIRED-123", InviteStatus.EXPIRED);
        expiredInvite.setExpireDate(LocalDateTime.now().minusDays(5));

        invitationRepository.saveAll(List.of(pendingInvite, acceptedNorth, acceptedSouth, expiredInvite));

        // ---- ALERTS ----
        Alert a1 = new Alert("99-ZZ-99", getSpot(parkGlicinias, 0, 0, 3));    // recent, unresolved
        Alert a2 = new Alert("88-YY-88", getSpot(parkUA, 0, 0, 2));
        a2.setResolved(true);
        a2.setAlertTime(LocalDateTime.now().minusDays(7));
        Alert a3 = new Alert("11-XY-22", getSpot(parkRossio, 0, 0, 1));        // recent, unresolved
        Alert a4 = new Alert("77-AB-55", getSpot(parkGlicinias, 2, 0, 4));
        a4.setResolved(true);
        a4.setAlertTime(LocalDateTime.now().minusDays(3));
        Alert a5 = new Alert("33-KL-66", getSpot(parkRossio, 0, 1, 0));
        a5.setAlertTime(LocalDateTime.now().minusHours(6));

        alertRepository.saveAll(List.of(a1, a2, a3, a4, a5));

        // ---- OCCUPANCY HISTORY ----
        List<SpotEntry> entries = new ArrayList<>();
        flattenSpots(parkGlicinias).forEach(s -> entries.add(new SpotEntry(s, MALL)));
        flattenSpots(parkUA).forEach(s -> entries.add(new SpotEntry(s, OFFICE)));
        flattenSpots(parkRossio).forEach(s -> entries.add(new SpotEntry(s, CITY)));
        seedOccupancyHistory(entries);
    }

    // =========================================================================
    // PARK BUILDERS
    // =========================================================================

    private Park buildPark(String name, String address,
            LocalTime open, LocalTime close,
            double subValue, User manager, Visibility visibility) {
        Park park = Park.builder()
            .name(name)
            .address(address)
            .openTime(open)
            .closureTime(close)
            .subscriptionValue(subValue)
            .manager(manager)
            .visibility(visibility)
            .build();
        manager.setPark(park);
        return park;
    }

    /**
     * Parque Glicinias — shopping mall, 3 floors, 60 spots.
     *
     *   Piso -1: Setor A (10) + Setor B (10)
     *   Piso  0: Setor C (10) + Setor D (10)
     *   Piso  1: Setor E (10) + Setor F (10)
     *
     * Spots marked BOOKED match the subscriptions created in run():
     *   A-02 (floor 0, section 0, idx 1) → clientDemo
     *   D-01 (floor 1, section 1, idx 0) → clientMiguel
     */
    private void addGliciniasFloors(Park park) {
        // ---- Piso -1 ----
        Floor b1 = addFloor("Piso -1", park);
        Section sA = addSection("Setor A", b1);
        Section sB = addSection("Setor B", b1);

        sA.addSpot(spot("A-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "12-AB-34", sA));
        sA.addSpot(spot("A-02", SpotType.STANDARD,        true,  SpotState.BOOKED,    false, null,       sA)); // clientDemo sub
        sA.addSpot(spot("A-03", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "56-CD-78", sA));
        sA.addSpot(spot("A-04", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-05", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "99-EF-01", sA));
        sA.addSpot(spot("A-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-07", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "23-GH-45", sA));
        sA.addSpot(spot("A-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "67-IJ-89", sA));

        sB.addSpot(spot("B-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "44-MK-44", sB));
        sB.addSpot(spot("B-02", SpotType.ELECTRIC,        true,  SpotState.INACTIVE,  false, null,       sB));
        sB.addSpot(spot("B-03", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-04", SpotType.MOTO,            true,  SpotState.ACTIVE,    true,  "33-LM-77", sB));
        sB.addSpot(spot("B-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "88-NO-11", sB));
        sB.addSpot(spot("B-07", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-08", SpotType.STANDARD,        false, SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "22-PQ-55", sB));
        sB.addSpot(spot("B-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));

        // ---- Piso 0 ----
        Floor g0 = addFloor("Piso 0", park);
        Section sC = addSection("Setor C", g0);
        Section sD = addSection("Setor D", g0);

        sC.addSpot(spot("C-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "44-RS-66", sC));
        sC.addSpot(spot("C-02", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-03", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-TU-99", sC));
        sC.addSpot(spot("C-04", SpotType.MOTO,            true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "77-VW-33", sC));
        sC.addSpot(spot("C-06", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-07", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "55-XY-22", sC));
        sC.addSpot(spot("C-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "88-ZA-44", sC));
        sC.addSpot(spot("C-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));

        sD.addSpot(spot("D-01", SpotType.STANDARD,        true,  SpotState.BOOKED,    false, null,       sD)); // clientMiguel sub
        sD.addSpot(spot("D-02", SpotType.MOTO,            true,  SpotState.ACTIVE,    true,  "33-BC-11", sD));
        sD.addSpot(spot("D-03", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-04", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "66-DE-88", sD));
        sD.addSpot(spot("D-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-FG-77", sD));
        sD.addSpot(spot("D-07", SpotType.MOTO,            true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "22-HI-55", sD));
        sD.addSpot(spot("D-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "99-JK-33", sD));

        // ---- Piso 1 ----
        Floor p1 = addFloor("Piso 1", park);
        Section sE = addSection("Setor E", p1);
        Section sF = addSection("Setor F", p1);

        sE.addSpot(spot("E-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sE));
        sE.addSpot(spot("E-02", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "77-LM-11", sE));
        sE.addSpot(spot("E-03", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    false, null,       sE));
        sE.addSpot(spot("E-04", SpotType.MOTO,            true,  SpotState.ACTIVE,    true,  "44-NO-66", sE));
        sE.addSpot(spot("E-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sE));
        sE.addSpot(spot("E-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-PQ-99", sE));
        sE.addSpot(spot("E-07", SpotType.STANDARD,        true,  SpotState.INACTIVE,  false, null,       sE));
        sE.addSpot(spot("E-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sE));
        sE.addSpot(spot("E-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "33-RS-77", sE));
        sE.addSpot(spot("E-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sE));

        sF.addSpot(spot("F-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "55-TU-22", sF));
        sF.addSpot(spot("F-02", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    false, null,       sF));
        sF.addSpot(spot("F-03", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "88-VW-44", sF));
        sF.addSpot(spot("F-04", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sF));
        sF.addSpot(spot("F-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "66-XY-11", sF));
        sF.addSpot(spot("F-06", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    false, null,       sF));
        sF.addSpot(spot("F-07", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "22-ZA-55", sF));
        sF.addSpot(spot("F-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sF));
        sF.addSpot(spot("F-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "99-BC-33", sF));
        sF.addSpot(spot("F-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sF));
    }

    /**
     * Parque Universidade de Aveiro — office/university, 2 floors, 40 spots.
     *
     *   Piso 0: Setor A (10) + Setor B (10)
     *   Piso 1: Setor C (10) + Setor D (10)
     *
     * Spots marked BOOKED:
     *   A-03 (floor 0, section 0, idx 2) → clientAna
     */
    private void addUAFloors(Park park) {
        // ---- Piso 0 ----
        Floor p0 = addFloor("Piso 0", park);
        Section sA = addSection("Setor A", p0);
        Section sB = addSection("Setor B", p0);

        sA.addSpot(spot("A-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "12-AB-34", sA));
        sA.addSpot(spot("A-02", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "56-CD-78", sA));
        sA.addSpot(spot("A-03", SpotType.STANDARD,        true,  SpotState.BOOKED,    false, null,       sA)); // clientAna sub
        sA.addSpot(spot("A-04", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-05", SpotType.MOTO,            true,  SpotState.ACTIVE,    true,  "23-GH-45", sA));
        sA.addSpot(spot("A-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-07", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "67-IJ-89", sA));
        sA.addSpot(spot("A-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "44-DD-44", sA));
        sA.addSpot(spot("A-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "55-EE-55", sA));

        sB.addSpot(spot("B-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-02", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "33-FF-33", sB));
        sB.addSpot(spot("B-03", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "77-GG-77", sB));
        sB.addSpot(spot("B-04", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-05", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "88-HH-88", sB));
        sB.addSpot(spot("B-07", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-08", SpotType.STANDARD,        true,  SpotState.INACTIVE,  false, null,       sB));
        sB.addSpot(spot("B-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "99-II-99", sB));
        sB.addSpot(spot("B-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));

        // ---- Piso 1 ----
        Floor p1 = addFloor("Piso 1", park);
        Section sC = addSection("Setor C", p1);
        Section sD = addSection("Setor D", p1);

        sC.addSpot(spot("C-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-JJ-11", sC));
        sC.addSpot(spot("C-02", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-03", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "22-KK-22", sC));
        sC.addSpot(spot("C-04", SpotType.MOTO,            true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "33-LL-33", sC));
        sC.addSpot(spot("C-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-07", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "44-MM-44", sC));
        sC.addSpot(spot("C-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "55-NN-55", sC));
        sC.addSpot(spot("C-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));

        sD.addSpot(spot("D-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-02", SpotType.MOTO,            true,  SpotState.ACTIVE,    true,  "66-OO-66", sD));
        sD.addSpot(spot("D-03", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-04", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "77-PP-77", sD));
        sD.addSpot(spot("D-05", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "88-QQ-88", sD));
        sD.addSpot(spot("D-07", SpotType.MOTO,            true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "99-RR-99", sD));
        sD.addSpot(spot("D-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sD));
        sD.addSpot(spot("D-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-SS-11", sD));
    }

    /**
     * Parque Rossio — city centre, 1 floor, 3 sections, 30 spots.
     *
     *   Piso 0: Setor A (10) + Setor B (10) + Setor C (10)
     */
    private void addRossioFloors(Park park) {
        Floor p0 = addFloor("Piso 0", park);
        Section sA = addSection("Setor A", p0);
        Section sB = addSection("Setor B", p0);
        Section sC = addSection("Setor C", p0);

        sA.addSpot(spot("A-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-AA-11", sA));
        sA.addSpot(spot("A-02", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-03", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "22-BB-22", sA));
        sA.addSpot(spot("A-04", SpotType.MOTO,            true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "33-CC-33", sA));
        sA.addSpot(spot("A-06", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-07", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "44-DD-55", sA));
        sA.addSpot(spot("A-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));
        sA.addSpot(spot("A-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "55-EE-66", sA));
        sA.addSpot(spot("A-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sA));

        sB.addSpot(spot("B-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-02", SpotType.ELECTRIC,        true,  SpotState.ACTIVE,    true,  "66-FF-77", sB));
        sB.addSpot(spot("B-03", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-04", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-05", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "77-GG-88", sB));
        sB.addSpot(spot("B-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-07", SpotType.STANDARD,        true,  SpotState.INACTIVE,  false, null,       sB));
        sB.addSpot(spot("B-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "88-HH-99", sB));
        sB.addSpot(spot("B-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sB));
        sB.addSpot(spot("B-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "99-II-11", sB));

        sC.addSpot(spot("C-01", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "11-JJ-22", sC));
        sC.addSpot(spot("C-02", SpotType.MOTO,            true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-03", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "22-KK-33", sC));
        sC.addSpot(spot("C-04", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-05", SpotType.REDUCED_MOBILITY,false, SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-06", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "33-LL-44", sC));
        sC.addSpot(spot("C-07", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-08", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "44-MM-55", sC));
        sC.addSpot(spot("C-09", SpotType.STANDARD,        true,  SpotState.ACTIVE,    false, null,       sC));
        sC.addSpot(spot("C-10", SpotType.STANDARD,        true,  SpotState.ACTIVE,    true,  "55-NN-66", sC));
    }

    // =========================================================================
    // OCCUPANCY HISTORY
    // =========================================================================

    private void seedOccupancyHistory(List<SpotEntry> entries) {
        Instant base = Instant.now().minus(HISTORY_DAYS, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
        // Extend to end of today so today's full 24 h are always seeded
        Instant endOfToday = LocalDate.now(LISBON).plusDays(1).atStartOfDay(LISBON).toInstant();
        int totalSteps = (int) (ChronoUnit.MINUTES.between(base, endOfToday) / INTERVAL_MINUTES);
        Instant alignmentTime = Instant.now().minus(3, ChronoUnit.MINUTES);

        List<OccupancyEvent> batch = new ArrayList<>(2000);

        String sql = "INSERT INTO occupancy_event (time, parking_spot_id, occupied, license_plate) VALUES (?, ?, ?, ?)";

        for (SpotEntry entry : entries) {
            ParkingSpot spot = entry.spot();
            long spotId = spot.getId();
            int parkType = entry.parkType();

            for (int step = 0; step <= totalSteps; step++) {
                Instant instant = base.plus((long) step * INTERVAL_MINUTES, ChronoUnit.MINUTES);
                ZonedDateTime dt = instant.atZone(LISBON);

                double prob   = occupancyProb(dt.getHour(), dt.getDayOfWeek().getValue(), parkType);
                boolean occ   = deterministicOccupied(spotId, dt.getDayOfYear(), step, prob);
                String plate  = occ ? syntheticPlate(spotId, dt.getDayOfYear(), step) : null;

                batch.add(new OccupancyEvent(instant, spotId, occ, plate));

                if (batch.size() >= 2000) {
                    executeBatch(sql, batch);
                    batch.clear();
                }
            }

            batch.add(new OccupancyEvent(alignmentTime, spotId, spot.isOccupied(), spot.getLicensePlate()));
        }

        if (!batch.isEmpty()) {
            executeBatch(sql, batch);
        }
    }

    private void executeBatch(String sql, List<OccupancyEvent> batch) {
        jdbcTemplate.batchUpdate(sql, batch, batch.size(), (PreparedStatement ps, OccupancyEvent event) -> {
            ps.setTimestamp(1, Timestamp.from(event.getTime()));
            ps.setLong(2, event.getParkingSpotId());
            ps.setBoolean(3, event.getOccupied() );
            ps.setString(4, event.getLicensePlate());
        });
    }

    /**
     * Returns the probability that a spot is occupied given the time and park type.
     *
     * The three profiles produce clearly different graph shapes:
     *   MALL   — high on weekends, evening peaks on weekdays, near-zero overnight
     *   OFFICE — saturated Mon–Fri 09–18 h, nearly empty on weekends
     *   CITY   — moderate and steady throughout the day, mild lunch peak
     */
    private double occupancyProb(int hour, int dayOfWeek, int parkType) {
        boolean weekend = dayOfWeek >= 6;
        return switch (parkType) {
            case MALL -> {
                if (weekend) {
                    if (hour >= 11 && hour < 14) yield 0.88;
                    if (hour >= 14 && hour < 17) yield 0.83;
                    if (hour >= 17 && hour < 20) yield 0.76;
                    if (hour >=  9 && hour < 23) yield 0.56;
                    yield 0.03;
                } else {
                    if (hour >= 12 && hour < 14) yield 0.68;
                    if (hour >= 18 && hour < 21) yield 0.73;
                    if (hour >= 10 && hour < 22) yield 0.49;
                    if (hour >=  9)              yield 0.22;
                    yield 0.02;
                }
            }
            case OFFICE -> {
                if (weekend) yield (hour >= 9 && hour < 14) ? 0.10 : 0.04;
                if (hour >=  9 && hour < 18) yield 0.89;
                if (hour ==  8 || hour == 18) yield 0.62;
                if (hour ==  7 || hour == 19) yield 0.28;
                yield 0.04;
            }
            case CITY -> {
                if (weekend) {
                    if (hour >= 11 && hour < 19) yield 0.67;
                    if (hour >=  9)              yield 0.45;
                    yield 0.10;
                } else {
                    if (hour >= 12 && hour < 14) yield 0.73;
                    if (hour >=  9 && hour < 20) yield 0.58;
                    if (hour >=  7 && hour < 22) yield 0.36;
                    yield 0.08;
                }
            }
            default -> 0.30;
        };
    }

    /**
     * Deterministic pseudo-random occupancy decision.
     * Uses a sin-based hash so the result is repeatable across restarts,
     * varies day-to-day, and produces no obvious visual pattern in the graph.
     */
    private boolean deterministicOccupied(long spotId, int dayOfYear, int step, double prob) {
        double x = Math.sin(spotId * 127.1 + dayOfYear * 4591.3 + step * 311.7);
        double hash = x * 0.5 + 0.5; // map [-1,1] → [0,1]
        return hash < prob;
    }

    private static final String[] PLATE_PREFIXES = {
        "AB", "AC", "AF", "AG", "AH", "AJ", "AL", "AM", "AN", "AP",
        "BA", "BC", "BD", "BE", "BF", "BG", "BH", "BJ", "BK", "BL"
    };

    /** Generates a realistic Portuguese-style licence plate (LL-NN-LL). */
    private String syntheticPlate(long spotId, int dayOfYear, int step) {
        int h  = (int) Math.abs(spotId * 31L + dayOfYear * 17L + step * 7L);
        String l1 = PLATE_PREFIXES[h % PLATE_PREFIXES.length];
        int    n  = (h / PLATE_PREFIXES.length) % 100;
        String l2 = PLATE_PREFIXES[(h / 1000) % PLATE_PREFIXES.length];
        return String.format("%s-%02d-%s", l1, n, l2);
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

>>>>>>> origin/develop
    private User createUser(String name, String email, String rawPassword, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        return userRepository.save(user);
    }

<<<<<<< HEAD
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
=======
    private Floor addFloor(String name, Park park) {
        Floor floor = new Floor(name, park);
        park.addFloor(floor);
        return floor;
    }

    private Section addSection(String name, Floor floor) {
        Section section = new Section(name, floor);
        floor.addSection(section);
        return section;
    }

    private ParkingSpot spot(String name, SpotType type, boolean bookable,
        SpotState state, boolean occupied, String plate, Section section) {
        ParkingSpot s = new ParkingSpot(name, type, section, bookable);
        s.setState(state);
        s.setOccupied(occupied);
        s.setLicensePlate(plate);
        return s;
    }

    private ParkingSpot getSpot(Park park, int floorIdx, int sectionIdx, int spotIdx) {
        return park.getFloors().get(floorIdx).getSections().get(sectionIdx).getSpots().get(spotIdx);
>>>>>>> origin/develop
    }

    private List<ParkingSpot> flattenSpots(Park park) {
        return park.getFloors().stream()
<<<<<<< HEAD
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
=======
            .flatMap(f -> f.getSections().stream())
            .flatMap(s -> s.getSpots().stream())
            .toList();
>>>>>>> origin/develop
    }
}
