package com.mycompany.pbl.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.RequestManager;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoomPreferenceRequest;
import com.mycompany.pbl.RoommateMatchingEngine;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.SkillRequestManager;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.AppNotification;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.AppMeta;
import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.model.InboxItem;
import com.mycompany.pbl.model.PaymentRecord;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.model.OsmPlace;
import com.mycompany.pbl.model.OwnerAccount;
import com.mycompany.pbl.model.RequestStatus;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.repository.BuildingRepository;
import com.mycompany.pbl.repository.RoomRepository;
import com.mycompany.pbl.repository.StudentRepository;
import com.mycompany.pbl.repository.jpa.StudentJpaRepository;
import com.mycompany.pbl.repository.jpa.AdminAccountJpaRepository;
import com.mycompany.pbl.repository.jpa.AppMetaJpaRepository;
import com.mycompany.pbl.repository.jpa.HostelJoinRequestJpaRepository;
import com.mycompany.pbl.repository.jpa.HostelRegistrationRequestJpaRepository;
import com.mycompany.pbl.repository.jpa.HostelReviewJpaRepository;
import com.mycompany.pbl.repository.jpa.NotificationJpaRepository;
import com.mycompany.pbl.repository.jpa.OwnerAccountJpaRepository;
import com.mycompany.pbl.repository.jpa.PaymentJpaRepository;
import com.mycompany.pbl.repository.jpa.RoomPreferenceRequestJpaRepository;
import com.mycompany.pbl.repository.jpa.RoommateRequestJpaRepository;
import com.mycompany.pbl.repository.jpa.SkillRequestJpaRepository;
import com.mycompany.pbl.repository.jpa.UnblockRequestJpaRepository;
import com.mycompany.pbl.utility.HostelUtils;
import com.mycompany.pbl.utility.LocationUtils;
import com.mycompany.pbl.utility.RoomPreferenceUtils;
import com.mycompany.pbl.utility.RoomPricingUtils;
import com.mycompany.pbl.utility.SkillProfileHelper;
import com.mycompany.pbl.utility.ValidationUtil;

import jakarta.annotation.PostConstruct;

@Service
public class AppStateService {

    private final List<Student> students = new ArrayList<>();
    private final List<AdminAccount> admins = new ArrayList<>();
    private final List<Room> rooms = new ArrayList<>();
    private final List<Building> buildings = new ArrayList<>();
    private final List<HostelRegistrationRequest> ownerHostelRequests = new ArrayList<>();
    private final List<HostelJoinRequest> joinRequests = new ArrayList<>();
    private final List<AppNotification> notifications = new ArrayList<>();
    private final List<UnblockRequest> unblockRequests = new ArrayList<>();
    private final List<PaymentRecord> payments = new ArrayList<>();
    private final List<HostelReview> hostelReviews = new ArrayList<>();
    private final List<RoomPreferenceRequest> roomPreferenceRequests = new ArrayList<>();
    private final List<OwnerAccount> owners = new ArrayList<>();
    private final Map<String, String> studentBookedBuilding = new HashMap<>();
    private final Set<String> blockedStudents = new HashSet<>();
    private final Map<String, BookingStatus> bookingStatus = new HashMap<>();
    private final RoommateMatchingEngine matchingEngine = new RoommateMatchingEngine();
    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;
    private final AdminAccountJpaRepository adminJpa;
    private final HostelJoinRequestJpaRepository joinJpa;
    private final HostelRegistrationRequestJpaRepository ownerHostelRequestJpa;
    private final OwnerAccountJpaRepository ownerJpa;
    private final RoommateRequestJpaRepository roommateJpa;
    private final SkillRequestJpaRepository skillJpa;
    private final RoomPreferenceRequestJpaRepository roomPreferenceJpa;
    private final NotificationJpaRepository notificationJpa;
    private final UnblockRequestJpaRepository unblockJpa;
    private final PaymentJpaRepository paymentJpa;
    private final HostelReviewJpaRepository reviewJpa;
    private final AppMetaJpaRepository metaJpa;
    private final StudentJpaRepository studentJpa;
    private final HostelJoinService hostelJoinService;
    private final AuthService authService;
    private final OsmLocationService osmLocationService;

    public AppStateService(StudentRepository studentRepository,
                           RoomRepository roomRepository,
                           BuildingRepository buildingRepository,
                           AdminAccountJpaRepository adminJpa,
                           HostelJoinRequestJpaRepository joinJpa,
                           HostelRegistrationRequestJpaRepository ownerHostelRequestJpa,
                           OwnerAccountJpaRepository ownerJpa,
                           RoommateRequestJpaRepository roommateJpa,
                           SkillRequestJpaRepository skillJpa,
                           RoomPreferenceRequestJpaRepository roomPreferenceJpa,
                           NotificationJpaRepository notificationJpa,
                           UnblockRequestJpaRepository unblockJpa,
                           PaymentJpaRepository paymentJpa,
                           HostelReviewJpaRepository reviewJpa,
                           AppMetaJpaRepository metaJpa,
                           StudentJpaRepository studentJpa,
                           HostelJoinService hostelJoinService,
                           AuthService authService,
                           OsmLocationService osmLocationService) {
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
        this.buildingRepository = buildingRepository;
        this.adminJpa = adminJpa;
        this.joinJpa = joinJpa;
        this.ownerHostelRequestJpa = ownerHostelRequestJpa;
        this.ownerJpa = ownerJpa;
        this.roommateJpa = roommateJpa;
        this.skillJpa = skillJpa;
        this.roomPreferenceJpa = roomPreferenceJpa;
        this.notificationJpa = notificationJpa;
        this.unblockJpa = unblockJpa;
        this.paymentJpa = paymentJpa;
        this.reviewJpa = reviewJpa;
        this.metaJpa = metaJpa;
        this.studentJpa = studentJpa;
        this.hostelJoinService = hostelJoinService;
        this.authService = authService;
        this.osmLocationService = osmLocationService;
    }

    @PostConstruct
    public void init() {
        students.addAll(studentRepository.findAll());
        rooms.addAll(roomRepository.findAll());
        buildings.addAll(buildingRepository.findAll());
        ownerHostelRequests.addAll(ownerHostelRequestJpa.findAll());
        joinRequests.addAll(joinJpa.findAll());
        admins.addAll(adminJpa.findAll());
        owners.addAll(ownerJpa.findAll());
        RequestManager.replaceAll(roommateJpa.findAll());
        SkillRequestManager.replaceAll(skillJpa.findAll());
        roomPreferenceRequests.addAll(roomPreferenceJpa.findAll());
        notifications.addAll(notificationJpa.findAll());
        unblockRequests.addAll(unblockJpa.findAll());
        payments.addAll(paymentJpa.findAll());
        hostelReviews.addAll(reviewJpa.findAll());
        purgeAllDemoSeedData();
        normalizeStoredLocations();
        repairStaleAssignedStudentFees();
        restoreBookingStateFromDbOnly();
        restoreBlockedStateFromDb();
        syncAllRoomPricesFromAmenities();
    }

    private void syncAllRoomPricesFromAmenities() {
        boolean changed = false;
        for (Room room : rooms) {
            double computed = RoomPricingUtils.calculateMonthlyPricePerBed(room);
            if (Math.abs(room.getMonthlyPricePerBed() - computed) > 0.01) {
                room.setMonthlyPricePerBed(computed);
                changed = true;
            }
        }
        if (changed) {
            persistRooms();
        }
    }

    private void normalizeStoredLocations() {
        boolean buildingsChanged = false;
        boolean studentsChanged = false;
        for (Building building : buildings) {
            String normalized = normalizeLocation(building.getLocation());
            if (normalized != null && !normalized.equals(building.getLocation())) {
                building.setLocation(normalized);
                buildingsChanged = true;
            }
        }
        for (Student student : students) {
            String normalized = normalizeLocation(student.getPreferredLocation());
            if (normalized != null && !normalized.equals(student.getPreferredLocation())) {
                student.setPreferredLocation(normalized);
                studentsChanged = true;
            }
        }
        if (buildingsChanged) {
            persistBuildings();
        }
        if (studentsChanged) {
            persistStudents();
        }
    }

    public String normalizeLocation(String location) {
        if (location == null || location.isBlank()) {
            return location;
        }
        String trimmed = location.trim();
        if (!LocationUtils.looksLikeCoordinates(trimmed)) {
            return trimmed;
        }
        double[] coords = LocationUtils.parseCoordinates(trimmed);
        if (coords == null) {
            return trimmed;
        }
        return osmLocationService.reverse(coords[0], coords[1])
                .map(OsmPlace::getDisplayName)
                .filter(name -> !name.isBlank())
                .orElse(trimmed);
    }

    private static final Set<String> DEMO_STUDENT_EMAILS = Set.of(
            "ali@student.com", "sara@student.com");
    private static final Set<String> DEMO_WARDEN_EMAILS = Set.of(
            "boysadmin@warden.com", "girlsadmin@warden.com",
            "boysadmin@admin.com", "girlsadmin@admin.com",
            "example@admin.com", "example@warden.com", "ali@warden.com");
    private static final Set<String> DEMO_OWNER_EMAILS = Set.of(
            "example@owner.com", "ali@owner.com", "owner@hostel.com");

    private void purgeAllDemoSeedData() {
        students.removeIf(s -> {
            String email = s.getEmail() != null ? s.getEmail().toLowerCase() : "";
            if (DEMO_STUDENT_EMAILS.contains(email)) {
                studentJpa.delete(s);
                return true;
            }
            return false;
        });
        admins.removeIf(a -> {
            String email = a.getEmail() != null ? a.getEmail().toLowerCase() : "";
            if (DEMO_WARDEN_EMAILS.contains(email)) {
                adminJpa.delete(a);
                return true;
            }
            return false;
        });
        owners.removeIf(o -> {
            String email = o.getEmail() != null ? o.getEmail().toLowerCase() : "";
            if (DEMO_OWNER_EMAILS.contains(email)) {
                ownerJpa.delete(o);
                return true;
            }
            return false;
        });
        roommateJpa.findAll().stream()
                .filter(r -> "REQ_MOCK_1".equals(r.getRequestId()))
                .forEach(r -> {
                    roommateJpa.delete(r);
                    RequestManager.replaceAll(roommateJpa.findAll());
                });
    }

    private void restoreBlockedStateFromDb() {
        blockedStudents.clear();
        for (Student s : students) {
            if (s.isAccountBlocked()) {
                blockedStudents.add(s.getStudentId());
            }
        }
    }

    private void repairStaleAssignedStudentFees() {
        boolean changed = false;
        for (Student s : students) {
            if (s.getAssignedRoomId() == null || s.getAssignedRoomId().isBlank()) {
                continue;
            }
            Room room = getRoom(s.getAssignedRoomId());
            if (room == null) {
                continue;
            }
            double roomRent = roomFeeDue(room);
            if (roomRent <= 0) {
                continue;
            }
            if (s.getHostelFeeDue() > roomRent + 0.01 && s.getHostelFeePaid() <= 0.01) {
                s.setHostelFeeDue(roomRent);
                changed = true;
            } else if (s.getHostelFeePaid() >= roomRent - 0.01
                    && s.getHostelFeeDue() > roomRent + 0.01) {
                s.setHostelFeeDue(Math.max(0.0, roomRent - s.getHostelFeePaid()));
                changed = true;
            }
            if (s.getOutstandingBalance() <= 0.01 && s.getHostelFeePaid() > 0.01
                    && !s.isPaymentVerified()) {
                s.setPaymentVerified(true);
                s.setAssignmentStatus("confirmed");
                changed = true;
            }
        }
        if (changed) {
            persistStudents();
        }
    }

    private void restoreBookingStateFromDbOnly() {
        for (HostelJoinRequest j : joinRequests) {
            if (j.getStatus() == HostelJoinRequest.Status.BOOKED && j.getStudentId() != null) {
                studentBookedBuilding.put(j.getStudentId(), j.getBuildingId());
            }
        }
        for (Student s : students) {
            BookingStatus status = resolveBookingStatus(s);
            if (status != BookingStatus.NONE) {
                bookingStatus.put(s.getStudentId(), status);
            }
        }
    }

    private BookingStatus resolveBookingStatus(Student s) {
        if (s == null || s.getAssignedRoomId() == null || s.getAssignedRoomId().isBlank()) {
            return BookingStatus.NONE;
        }
        if ("confirmed".equalsIgnoreCase(s.getAssignmentStatus()) || s.isPaymentVerified()) {
            return BookingStatus.CONFIRMED;
        }
        if (s.getOutstandingBalance() <= 0.01 && s.getHostelFeePaid() > 0.01) {
            return BookingStatus.CONFIRMED;
        }
        if (s.getHostelFeePaid() > 0.01) {
            return BookingStatus.PAID;
        }
        if ("accepted".equalsIgnoreCase(s.getAssignmentStatus())) {
            return BookingStatus.ACCEPTED;
        }
        return BookingStatus.ASSIGNED;
    }

    public static String adminIdFromEmail(String email) {
        return new AuthService().adminIdFromEmail(email);
    }

    public String adminIdFromEmailInstance(String email) {
        return authService.adminIdFromEmail(email);
    }

    public AdminAccount findAdminByEmail(String email) {
        if (email == null) return null;
        String key = email.trim().toLowerCase();
        for (AdminAccount a : admins) {
            if (key.equalsIgnoreCase(a.getEmail())) {
                return a;
            }
        }
        return null;
    }

    public AdminAccount findAdminById(String adminId) {
        if (adminId == null) return null;
        for (AdminAccount a : admins) {
            if (a.getAdminId() != null && adminId.equals(String.valueOf(a.getAdminId()))) {
                return a;
            }
            if (a.getEmail() != null && adminId.equalsIgnoreCase(a.getEmail())) {
                return a;
            }
        }
        return null;
    }

    public List<AdminAccount> getAllAdmins() {
        return new ArrayList<>(admins);
    }

    public List<AdminAccount> getAdminsForOwner(String ownerId) {
        if (ownerId == null) {
            return List.of();
        }
        OwnerAccount owner = findOwnerById(ownerId);
        String ownerEmail = owner != null ? owner.getEmail() : ownerId;
        Set<String> seen = new HashSet<>();
        List<AdminAccount> result = new ArrayList<>();
        for (AdminAccount w : getWardensForOwner(ownerEmail)) {
            if (seen.add(w.getEmail())) {
                result.add(w);
            }
        }
        Set<String> assignedIds = buildings.stream()
                .filter(b -> ownerId.equals(b.getOwnerId()))
                .map(Building::getAssignedAdminId)
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet());
        for (AdminAccount a : admins) {
            String key = a.getEmail() != null ? a.getEmail() : String.valueOf(a.getAdminId());
            if (assignedIds.contains(a.getAdminId()) || assignedIds.contains(a.getEmail()) || assignedIds.contains(key)) {
                if (seen.add(key)) {
                    result.add(a);
                }
            }
        }
        return result;
    }

    private AdminAccount resolveAdmin(String adminIdOrEmail) {
        AdminAccount admin = findAdminById(adminIdOrEmail);
        if (admin == null) {
            admin = findAdminByEmail(adminIdOrEmail);
        }
        return admin;
    }


    public List<OwnerAccount> getAllOwners() {
        return new ArrayList<>(owners);
    }

    public OwnerAccount findOwnerByEmail(String email) {
        if (email == null) return null;
        String key = email.trim().toLowerCase();
        for (OwnerAccount owner : owners) {
            if (key.equalsIgnoreCase(owner.getEmail())) {
                return owner;
            }
        }
        return null;
    }

    public OwnerAccount findOwnerById(String ownerId) {
        if (ownerId == null) return null;
        for (OwnerAccount owner : owners) {
            if (ownerId.equals(owner.getOwnerId())) {
                return owner;
            }
        }
        return null;
    }

    public boolean createOwnerByAdmin(String email, String password, String displayName) {
        if (!ValidationUtil.isValidOwnerEmail(email) || !ValidationUtil.isValidPassword(password)) {
            return false;
        }
        if (findOwnerByEmail(email) != null) {
            return false;
        }
        String ownerId = email.trim().toLowerCase();
        OwnerAccount owner = new OwnerAccount(ownerId, ownerId, password,
                displayName != null && !displayName.isBlank() ? displayName.trim() : ownerId);
        owner.setCreatedByAdmin(true);
        owners.add(owner);
        persistOwners();
        return true;
    }

    public boolean createWardenByOwner(String ownerEmail, String wardenEmail, String password, String displayName) {
        if (ownerEmail == null || !authService.validateAdminSignup(wardenEmail, password)) {
            return false;
        }
        if (isOwnerBlocked(ownerEmail) || findOwnerByEmail(ownerEmail) == null || findAdminByEmail(wardenEmail) != null) {
            return false;
        }
        AdminAccount warden = new AdminAccount((Long) null, wardenEmail.trim().toLowerCase(), password,
                displayName != null && !displayName.isBlank() ? displayName.trim() : wardenEmail.trim().toLowerCase());
        assignAdminIdIfMissing(warden);
        warden.setApproved(true);
        warden.setManagedByOwnerId(ownerEmail.trim().toLowerCase());
        admins.add(warden);
        persistAdmins();
        notifyUser(warden.getEmail(), "Your warden account was created. You can log in now.",
                AppNotification.Type.INFO);
        return true;
    }

    public List<AdminAccount> getWardensForOwner(String ownerEmail) {
        if (ownerEmail == null) {
            return List.of();
        }
        String key = ownerEmail.trim().toLowerCase();
        return admins.stream()
                .filter(a -> key.equalsIgnoreCase(a.getManagedByOwnerId()))
                .collect(Collectors.toList());
    }

    public boolean signupOwner(String email, String password, String displayName) {
        if (email == null || !email.toLowerCase().endsWith("@owner.com")) {
            return false;
        }
        if (findOwnerByEmail(email) != null) {
            return false;
        }
        String ownerId = email.trim().toLowerCase();
        if (findOwnerById(ownerId) != null) {
            return false;
        }
        owners.add(new OwnerAccount(ownerId, ownerId, password,
                displayName != null && !displayName.isBlank() ? displayName : ownerId));
        persistOwners();
        return true;
    }

    public boolean signupAdmin(String email, String password, String displayName) {
        return signupAdmin(email, password, displayName, null);
    }

    public boolean signupAdmin(String email, String password, String displayName, String gender) {
        if (!authService.validateAdminSignup(email, password)) {
            return false;
        }
        if (findAdminByEmail(email) != null) {
            return false;
        }
        AdminAccount newAdmin = new AdminAccount((Long) null,
                email.toLowerCase(),
                password,
                displayName != null && !displayName.isBlank() ? displayName : email.toLowerCase());
        assignAdminIdIfMissing(newAdmin);
        if (gender != null && !gender.isBlank()) {
            String side = HostelUtils.hostelSideForGender(gender);
            if (!HostelUtils.isHostelTypeAssigned(side)) {
                return false;
            }
            newAdmin.setHostelSide(side);
        }
        newAdmin.setApproved(true);
        admins.add(newAdmin);
        persistAdmins();
        notifyUser(newAdmin.getEmail(), "Your warden account is ready. You can log in now.",
                AppNotification.Type.INFO);
        return true;
    }


    public List<AdminAccount> getPendingAdminRegistrations() {
        return admins.stream()
                .filter(a -> !a.isApproved())
                .collect(Collectors.toList());
    }

    public boolean approveAdminRegistration(String adminId) {
        AdminAccount admin = findAdminById(adminId);
        if (admin == null) {
            return false;
        }
        if (admin.isApproved()) {
            return true;
        }
        admin.setApproved(true);
        persistAdmins();
        notifyUser(adminId, "Your admin account has been approved! You can now log in.", AppNotification.Type.INFO);
        return true;
    }

    public boolean rejectAdminRegistration(String adminId) {
        AdminAccount admin = findAdminById(adminId);
        if (admin == null || admin.isApproved()) {
            return false;
        }
        admins.remove(admin);
        adminJpa.delete(admin);
        return true;
    }

public Optional<SessionUser> login(String emailOrId, String password) {
        String key = emailOrId.trim().toLowerCase();
        if ("admin@syncstay.com".equals(key) && "123456".equals(password)) {
            return Optional.of(new SessionUser(UserRole.SUPER_ADMIN, "admin@syncstay.com",
                    "Platform Admin", "admin@syncstay.com"));
        }

        if (key.endsWith("@owner.com")) {
            OwnerAccount owner = findOwnerByEmail(key);
            if (owner != null && password.equals(owner.getPassword())) {
                return Optional.of(new SessionUser(UserRole.OWNER, owner.getOwnerId(),
                        owner.getDisplayName(), owner.getEmail()));
            }
            return Optional.empty();
        }
        if (key.endsWith("@warden.com") || key.endsWith("@admin.com")) {
            AdminAccount admin = findAdminByEmail(key);
            if (admin != null && password.equals(admin.getPassword())) {
                if (!admin.isApproved()) {
                    return Optional.of(new SessionUser(UserRole.WARDEN, "__PENDING__",
                            admin.getDisplayName(), admin.getEmail()));
                }
                return Optional.of(new SessionUser(UserRole.WARDEN, admin.getEmail(),
                        admin.getDisplayName(), admin.getEmail()));
            }
            return Optional.empty();
        }
        if (key.endsWith("@student.com")) {
            Student student = findStudentByEmail(key);
            if (student != null && password.equals(student.getPassword())) {
                if (student.isAccountBlocked()) {
                    blockedStudents.add(student.getStudentId());
                }
                return Optional.of(new SessionUser(UserRole.STUDENT, student.getStudentId(),
                        student.getName() != null ? student.getName() : student.getStudentId(),
                        student.getEmail()));
            }
        }
        return Optional.empty();
    }

    public List<RoommateRequest> getRoommateRequestsForAdmin(String adminId) {
        Set<String> studentIds = getStudentsForAdmin(adminId).stream()
                .map(Student::getStudentId)
                .collect(Collectors.toSet());
        return RequestManager.getAllRequests().stream()
                .filter(r -> studentIds.contains(r.getSenderId()) || studentIds.contains(r.getReceiverId()))
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsForAdmin(String adminId) {
        Set<String> buildingIds = new HashSet<>(getBuildingIdsForAdmin(adminId));
        if (buildingIds.isEmpty()) {
            return List.of();
        }
        return students.stream()
                .filter(s -> studentBelongsToAdminBuildings(s, buildingIds))
                .collect(Collectors.toList());
    }

    private boolean studentBelongsToAdminBuildings(Student s, Set<String> buildingIds) {
        if (joinRequests.stream()
                .anyMatch(j -> s.getStudentId().equals(j.getStudentId())
                        && adminIdMatchesBuilding(j, buildingIds)
                        && (j.getStatus() == HostelJoinRequest.Status.PENDING
                        || j.getStatus() == HostelJoinRequest.Status.BOOKED
                        || j.getStatus() == HostelJoinRequest.Status.LEFT))) {
            return true;
        }
        String booked = getBookedBuildingId(s.getStudentId());
        if (booked != null && buildingIds.contains(booked)) {
            return true;
        }
        if (s.getLastLeftRoomId() != null && !s.getLastLeftRoomId().isBlank()) {
            String leftBuilding = getBuildingIdForRoom(s.getLastLeftRoomId());
            return leftBuilding != null && buildingIds.contains(leftBuilding);
        }
        return false;
    }

    private boolean adminIdMatchesBuilding(HostelJoinRequest j, Set<String> buildingIds) {
        return j.getBuildingId() != null && buildingIds.contains(j.getBuildingId());
    }

    public boolean signupStudent(String email, String password, String name, String gender) {
        if (!authService.validateStudentSignup(email, password)) {
            return false;
        }
        if (findStudentByEmail(email) != null) {
            return false;
        }
        String id = email.trim().toLowerCase();
        Student s = new Student(id, password);
        s.setEmail(id);
        s.setName(name);
        s.setGender(gender);
        students.add(s);
        persistStudents();
        return true;
    }

    public boolean isBlocked(String studentId) {
        Student s = getStudent(studentId);
        return s != null && s.isAccountBlocked();
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public Student getStudent(String id) {
        return findStudentById(id);
    }

    public void saveStudent(Student student) {
        if (student == null) {
            return;
        }
        if (student.getPreferredLocation() != null) {
            student.setPreferredLocation(normalizeLocation(student.getPreferredLocation()));
        }
        persistStudents();
    }

    public Student findStudentById(String id) {
        if (id == null) return null;
        for (Student s : students) {
            if (id.equals(s.getStudentId())) return s;
        }
        return null;
    }

    public Student findStudentByEmail(String email) {
        if (email == null) return null;
        for (Student s : students) {
            if (email.equalsIgnoreCase(s.getEmail()) || email.equalsIgnoreCase(s.getStudentId())) {
                return s;
            }
        }
        return null;
    }

    public List<Building> getBuildings() {
        return new ArrayList<>(buildings);
    }

    public Building getBuilding(String id) {
        return buildings.stream().filter(b -> id.equals(b.getBuildingId())).findFirst().orElse(null);
    }

    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public List<Building> getBuildingsForAdmin(String adminId) {
        if (adminId == null) {
            return List.of();
        }
        AdminAccount admin = resolveAdmin(adminId);
        return buildings.stream()
                .filter(b -> adminId.equals(b.getAssignedAdminId())
                        || (admin != null && admin.getEmail() != null && admin.getEmail().equals(b.getAssignedAdminId())))
                .filter(b -> adminCanManageHostelSide(admin, b.getHostelSide()))
                .collect(Collectors.toList());
    }

    public List<String> getBuildingIdsForAdmin(String adminId) {
        return getBuildingsForAdmin(adminId).stream()
                .map(Building::getBuildingId)
                .collect(Collectors.toList());
    }

    public List<Room> getRoomsForAdmin(String adminId) {
        Set<String> buildingIds = new HashSet<>(getBuildingIdsForAdmin(adminId));
        if (buildingIds.isEmpty()) {
            return List.of();
        }
        return rooms.stream()
                .filter(r -> buildingIds.contains(resolveRoomBuildingId(r)))
                .collect(Collectors.toList());
    }

    public boolean adminOwnsRoom(String adminId, String roomId) {
        Room room = getRoom(roomId);
        if (room == null || adminId == null) {
            return false;
        }
        return getBuildingIdsForAdmin(adminId).contains(resolveRoomBuildingId(room));
    }

    public String getBuildingIdForRoom(String roomId) {
        Room room = getRoom(roomId);
        return room != null ? resolveRoomBuildingId(room) : null;
    }

    private static String resolveRoomBuildingId(Room room) {
        if (room.getBuildingId() != null && !room.getBuildingId().isBlank()) {
            return room.getBuildingId();
        }
        return room.getBlockName();
    }

    private int countRoomsInBuilding(String buildingId) {
        if (buildingId == null) {
            return 1;
        }
        long count = rooms.stream().filter(r -> buildingId.equals(resolveRoomBuildingId(r))).count();
        return count > 0 ? (int) count : 1;
    }

    public boolean roomMatchesStudentPreferences(String studentId, String roomId) {
        Student student = getStudent(studentId);
        Room room = getRoom(roomId);
        if (student == null || room == null) {
            return false;
        }
        String buildingId = resolveRoomBuildingId(room);
        Building building = getBuilding(buildingId);
        return RoomPreferenceUtils.matchesStudentPreferences(student, room, building,
                countRoomsInBuilding(buildingId));
    }

    public List<Room> getRoomsMatchingStudentPreferences(String studentId, List<Room> candidates) {
        Student student = getStudent(studentId);
        if (student == null || candidates == null) {
            return List.of();
        }
        return candidates.stream()
                .filter(r -> roomMatchesStudentPreferences(studentId, r.getRoomId()))
                .collect(Collectors.toList());
    }

    public List<Room> getRoomsMatchingPairPreferences(String student1Id, String student2Id, List<Room> candidates) {
        Student s1 = getStudent(student1Id);
        Student s2 = getStudent(student2Id);
        if (s1 == null || s2 == null || candidates == null) {
            return List.of();
        }
        return candidates.stream()
                .filter(r -> {
                    String buildingId = resolveRoomBuildingId(r);
                    Building building = getBuilding(buildingId);
                    int roomCount = countRoomsInBuilding(buildingId);
                    return RoomPreferenceUtils.matchesPairPreferences(s1, s2, r, building, roomCount);
                })
                .collect(Collectors.toList());
    }

    public double estimateRoomCostForStudent(String studentId, String roomId) {
        Student student = getStudent(studentId);
        Room room = getRoom(roomId);
        if (student == null || room == null) {
            return 0.0;
        }
        String buildingId = resolveRoomBuildingId(room);
        Building building = getBuilding(buildingId);
        return RoomPreferenceUtils.estimateMonthlyCostPerStudent(room, building, countRoomsInBuilding(buildingId));
    }

    public Room getRoom(String roomId) {
        return rooms.stream().filter(r -> roomId.equals(r.getRoomId())).findFirst().orElse(null);
    }

    public boolean adminHasAssignedHostel(String adminId) {
        return buildings.stream().anyMatch(b -> adminId != null && adminId.equals(b.getAssignedAdminId()));
    }

    public boolean assignAdminToBuilding(String buildingId, String adminId) {
        return assignAdminToBuilding(buildingId, adminId, null);
    }

    public boolean assignAdminToBuilding(String buildingId, String adminId, String hostelSide) {
        Building target = getBuilding(buildingId);
        AdminAccount admin = resolveAdmin(adminId);
        if (target == null || admin == null || admin.isAccountBlocked()) {
            return false;
        }
        String resolvedAdminKey = admin.getEmail() != null ? admin.getEmail() : String.valueOf(admin.getAdminId());
        String sideToAssign = normalizeHostelType(hostelSide != null ? hostelSide : target.getHostelSide());
        if (sideToAssign == null) {
            sideToAssign = normalizeHostelType(admin.getHostelSide());
        }
        if (sideToAssign == null) {
            return false;
        }

        for (Building building : buildings) {
            if (!buildingId.equals(building.getBuildingId()) && resolvedAdminKey.equals(building.getAssignedAdminId())) {
                building.setAssignedAdminId(null);
                building.setHostelSide(null);
            }
        }

        admin.setHostelSide(sideToAssign);
        target.setHostelSide(sideToAssign);
        target.setAssignedAdminId(resolvedAdminKey);
        applyHostelTypeToRooms(target.getBuildingId(), sideToAssign);
        persistAdmins();
        persistBuildings();
        persistRooms();
        notifyUser(resolvedAdminKey, "You were assigned to hostel " + target.getBuildingName() + ".", AppNotification.Type.INFO);
        return true;
    }

    private String wardenAccountKey(String adminIdOrEmail) {
        AdminAccount admin = resolveAdmin(adminIdOrEmail);
        if (admin == null) {
            return adminIdOrEmail;
        }
        return admin.getEmail() != null ? admin.getEmail() : String.valueOf(admin.getAdminId());
    }

    public List<Building> getHostelsAvailableForWardenRequest(String adminId) {
        AdminAccount admin = resolveAdmin(adminId);
        if (admin == null || admin.isAccountBlocked()) {
            return List.of();
        }
        String wardenKey = wardenAccountKey(adminId);
        return buildings.stream()
                .filter(b -> "approved".equalsIgnoreCase(b.getApprovalStatus()))
                .filter(b -> b.getAssignedAdminId() == null || b.getAssignedAdminId().isBlank())
                .filter(b -> adminCanManageHostelSide(admin, b.getHostelSide()))
                .filter(b -> !hasPendingWardenHostelRequest(wardenKey, b.getBuildingId()))
                .collect(Collectors.toList());
    }

    public List<HostelJoinRequest> getPendingWardenHostelRequestsForWarden(String adminId) {
        String wardenKey = wardenAccountKey(adminId);
        return joinRequests.stream()
                .filter(j -> j.isAdminToOwner() && j.getStatus() == HostelJoinRequest.Status.PENDING)
                .filter(j -> wardenKey.equals(j.getStudentId()))
                .collect(Collectors.toList());
    }

    public List<HostelJoinRequest> getPendingWardenHostelRequestsForOwner(String ownerId) {
        if (ownerId == null) {
            return List.of();
        }
        return joinRequests.stream()
                .filter(j -> j.isAdminToOwner() && j.getStatus() == HostelJoinRequest.Status.PENDING)
                .filter(j -> {
                    Building building = getBuilding(j.getBuildingId());
                    return building != null && ownerId.equals(building.getOwnerId());
                })
                .collect(Collectors.toList());
    }

    private boolean hasPendingWardenHostelRequest(String wardenKey, String buildingId) {
        return joinRequests.stream()
                .anyMatch(j -> j.isAdminToOwner()
                        && j.getStatus() == HostelJoinRequest.Status.PENDING
                        && buildingId.equals(j.getBuildingId())
                        && wardenKey.equals(j.getStudentId()));
    }

    public boolean sendWardenHostelRequest(String adminId, String buildingId) {
        AdminAccount admin = resolveAdmin(adminId);
        Building building = getBuilding(buildingId);
        if (admin == null || admin.isAccountBlocked() || building == null) {
            return false;
        }
        if (!"approved".equalsIgnoreCase(building.getApprovalStatus())) {
            return false;
        }
        if (building.getAssignedAdminId() != null && !building.getAssignedAdminId().isBlank()) {
            return false;
        }
        if (!adminCanManageHostelSide(admin, building.getHostelSide())) {
            return false;
        }
        String wardenKey = wardenAccountKey(adminId);
        if (hasPendingWardenHostelRequest(wardenKey, buildingId)) {
            return false;
        }
        String ownerId = building.getOwnerId();
        if (ownerId == null || ownerId.isBlank()) {
            return false;
        }
        String side = normalizeHostelType(building.getHostelSide());
        joinRequests.add(new HostelJoinRequest(buildingId, wardenKey, ownerId,
                side != null ? side : admin.getHostelSide(), true));
        persistJoinRequests();
        String wardenName = admin.getDisplayName() != null ? admin.getDisplayName() : wardenKey;
        notifyUser(ownerId, wardenName + " requested to manage " + building.getBuildingName() + ".",
                AppNotification.Type.REQUEST);
        return true;
    }

    public boolean ownerCanHandleWardenHostelRequest(String ownerId, String requestId) {
        if (ownerId == null || requestId == null) {
            return false;
        }
        HostelJoinRequest req = joinRequests.stream()
                .filter(j -> requestId.equals(j.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || !req.isAdminToOwner() || req.getStatus() != HostelJoinRequest.Status.PENDING) {
            return false;
        }
        Building building = getBuilding(req.getBuildingId());
        return building != null && ownerId.equals(building.getOwnerId());
    }

    public boolean approveWardenHostelRequest(String requestId) {
        HostelJoinRequest req = joinRequests.stream()
                .filter(j -> requestId.equals(j.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || !req.isAdminToOwner() || req.getStatus() != HostelJoinRequest.Status.PENDING) {
            return false;
        }
        Building building = getBuilding(req.getBuildingId());
        if (building == null || (building.getAssignedAdminId() != null && !building.getAssignedAdminId().isBlank())) {
            return false;
        }
        if (!assignAdminToBuilding(req.getBuildingId(), req.getStudentId(), building.getHostelSide())) {
            return false;
        }
        req.setStatus(HostelJoinRequest.Status.BOOKED);
        for (HostelJoinRequest other : joinRequests) {
            if (other.isAdminToOwner()
                    && other.getStatus() == HostelJoinRequest.Status.PENDING
                    && req.getBuildingId().equals(other.getBuildingId())
                    && !req.getRequestId().equals(other.getRequestId())) {
                other.setStatus(HostelJoinRequest.Status.REJECTED);
                notifyUser(other.getStudentId(), "Another warden was assigned to "
                        + building.getBuildingName() + ".", AppNotification.Type.INFO);
            }
        }
        persistJoinRequests();
        notifyUser(req.getStudentId(), "Your request to manage " + building.getBuildingName()
                + " was approved.", AppNotification.Type.INFO);
        return true;
    }

    public boolean rejectWardenHostelRequest(String requestId) {
        HostelJoinRequest req = joinRequests.stream()
                .filter(j -> requestId.equals(j.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || !req.isAdminToOwner() || req.getStatus() != HostelJoinRequest.Status.PENDING) {
            return false;
        }
        req.setStatus(HostelJoinRequest.Status.REJECTED);
        persistJoinRequests();
        Building building = getBuilding(req.getBuildingId());
        String hostelName = building != null ? building.getBuildingName() : req.getBuildingId();
        notifyUser(req.getStudentId(), "Your request to manage " + hostelName + " was rejected.",
                AppNotification.Type.INFO);
        return true;
    }

    public List<Building> getHostelsForStudent(Student student) {
        if (student == null) {
            return List.of();
        }
        if (!LocationUtils.hasRequiredLocation(student.getPreferredLocation())) {
            return List.of();
        }
        String side = HostelUtils.hostelSideForGender(student.getGender());
        String preferredLocation = student.getPreferredLocation();
        return buildings.stream()
                .filter(this::isLiveHostelForStudents)
                .filter(b -> side.equalsIgnoreCase(b.getHostelSide()))
                .filter(b -> LocationUtils.locationsMatch(preferredLocation, b.getLocation()))
                .collect(Collectors.toList());
    }

    public boolean isLiveHostelForStudents(Building building) {
        return building != null
                && "approved".equalsIgnoreCase(building.getApprovalStatus())
                && HostelUtils.isHostelTypeAssigned(building.getHostelSide());
    }

    public boolean isHostelReadyForRequests(Building building) {
        return building != null
                && building.getAssignedAdminId() != null
                && !building.getAssignedAdminId().isBlank();
    }

    public List<Building> getHostelsForGender(String gender) {
        String side = HostelUtils.hostelSideForGender(gender);
        return buildings.stream()
                .filter(b -> b.getAssignedAdminId() != null && !b.getAssignedAdminId().isBlank())
                .filter(b -> HostelUtils.isHostelTypeAssigned(b.getHostelSide()))
                .filter(b -> side.equalsIgnoreCase(b.getHostelSide()))
                .collect(Collectors.toList());
    }

    public void addBuilding(Building building, int floors, int roomsPerFloor) {
        addBuilding(building, floors, roomsPerFloor, null);
    }

    public void addBuilding(Building building, int floors, int roomsPerFloor, String floorRoomLayout) {
        building.setTotalFloors(floors);
        building.setRoomsPerFloor(roomsPerFloor);
        buildings.add(building);
        generateRooms(building, floorRoomLayout);
        persistBuildings();
        persistRooms();
        notifyAll("New hostel \"" + building.getBuildingName() + "\" listed by owner.", AppNotification.Type.INFO);
    }

    public List<Building> getBuildingsForOwner(String ownerId) {
        if (ownerId == null) {
            return List.of();
        }
        return buildings.stream()
                .filter(b -> ownerId.equals(b.getOwnerId()))
                .collect(Collectors.toList());
    }

    public boolean submitOwnerHostelRegistration(String ownerId, String buildingName, String hostelSide,
                                                 int floors, int roomsPerFloor, String location) {
        return submitOwnerHostelRegistration(ownerId, buildingName, hostelSide, floors, roomsPerFloor, location, 25000.0);
    }

    public boolean submitOwnerHostelRegistration(String ownerId, String buildingName, String hostelSide,
                                                 int floors, int roomsPerFloor, String location, double rentPerMonth) {
        return submitOwnerHostelRegistration(ownerId, buildingName, hostelSide, location, rentPerMonth, null, floors, roomsPerFloor);
    }

    public boolean submitOwnerHostelRegistration(String ownerId, String buildingName, String hostelSide,
                                                 String location, double rentPerMonth, int[] floorRooms) {
        return submitOwnerHostelRegistration(ownerId, buildingName, hostelSide, location, rentPerMonth, floorRooms, 0, 0);
    }

    private boolean submitOwnerHostelRegistration(String ownerId, String buildingName, String hostelSide,
                                                  String location, double rentPerMonth, int[] floorRooms,
                                                  int fallbackFloors, int fallbackRoomsPerFloor) {
        OwnerAccount owner = findOwnerById(ownerId);
        String normalizedSide = normalizeHostelType(hostelSide);
        if (owner == null || owner.isAccountBlocked() || buildingName == null || buildingName.isBlank() || normalizedSide == null) {
            return false;
        }
        if (location == null || location.isBlank()) {
            return false;
        }
        if (rentPerMonth <= 0) {
            return false;
        }
        List<Integer> floorCounts = com.mycompany.pbl.utility.HostelLayoutUtils.parseFloorRooms(floorRooms);
        if (floorCounts.isEmpty()) {
            if (fallbackFloors <= 0 || fallbackRoomsPerFloor <= 0) {
                return false;
            }
            floorCounts = new java.util.ArrayList<>(
                    java.util.Collections.nCopies(Math.max(fallbackFloors, 1), Math.max(fallbackRoomsPerFloor, 1)));
        }
        int floors = floorCounts.size();
        int roomsPerFloor = com.mycompany.pbl.utility.HostelLayoutUtils.maxRoomsPerFloor(floorCounts);
        String layout = com.mycompany.pbl.utility.HostelLayoutUtils.toLayout(floorCounts);
        boolean duplicatePending = ownerHostelRequests.stream()
                .anyMatch(r -> ownerId.equals(r.getOwnerId())
                        && r.getStatus() == RequestStatus.PENDING
                        && buildingName.equalsIgnoreCase(r.getBuildingName()));
        if (duplicatePending) {
            return false;
        }
        HostelRegistrationRequest request = new HostelRegistrationRequest(ownerId, owner.getDisplayName(), owner.getEmail(),
                buildingName.trim(), normalizedSide, floors, roomsPerFloor,
                location.trim());
        request.setRentPerMonth(rentPerMonth);
        request.setFloorRoomLayout(layout);
        ownerHostelRequests.add(request);
        persistOwnerHostelRequests();
        return true;
    }

    public boolean submitOwnerHostelRegistration(String ownerId, String buildingName, String hostelSide,
                                                 int floors, int roomsPerFloor) {
        return submitOwnerHostelRegistration(ownerId, buildingName, hostelSide, floors, roomsPerFloor, "Main Campus");
    }

    public List<HostelRegistrationRequest> getOwnerHostelRequests(String ownerId) {
        if (ownerId == null) {
            return List.of();
        }
        return ownerHostelRequests.stream()
                .filter(r -> ownerId.equals(r.getOwnerId()))
                .collect(Collectors.toList());
    }

    public List<HostelRegistrationRequest> getPendingOwnerHostelRequests() {
        return ownerHostelRequests.stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING)
                .collect(Collectors.toList());
    }

    public boolean approveOwnerHostelRequest(String requestId) {
        HostelRegistrationRequest req = ownerHostelRequests.stream()
                .filter(r -> requestId.equals(r.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || req.getStatus() != RequestStatus.PENDING) {
            return false;
        }
        String buildingId = "H" + (buildings.size() + 1);
        Building b = new Building(buildingId, req.getBuildingName(), req.getHostelSide(),
                req.getFloors(), req.getRoomsPerFloor(), null);
        b.setOwnerId(req.getOwnerId());
        b.setLocation(normalizeLocation(req.getLocation()));
        b.setRentPerMonth(req.getRentPerMonth() > 0 ? req.getRentPerMonth() : 25000.0);
        b.setApprovalStatus("approved");
        addBuilding(b, req.getFloors(), req.getRoomsPerFloor(), req.getFloorRoomLayout());
        req.setStatus(RequestStatus.APPROVED);
        persistOwnerHostelRequests();
        return true;
    }

    public boolean rejectOwnerHostelRequest(String requestId) {
        HostelRegistrationRequest req = ownerHostelRequests.stream()
                .filter(r -> requestId.equals(r.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || req.getStatus() != RequestStatus.PENDING) {
            return false;
        }
        req.setStatus(RequestStatus.DECLINED);
        persistOwnerHostelRequests();
        return true;
    }

    private void generateRooms(Building building) {
        generateRooms(building, null);
    }

    private void generateRooms(Building building, String floorRoomLayout) {
        List<Integer> perFloor = com.mycompany.pbl.utility.HostelLayoutUtils.parseLayout(floorRoomLayout);
        if (perFloor.isEmpty()) {
            int count = 0;
            for (int f = 1; f <= building.getTotalFloors(); f++) {
                for (int r = 1; r <= building.getRoomsPerFloor(); r++) {
                    count++;
                    addGeneratedRoom(building, f, r);
                }
            }
            assignDefaultRoomPrices(building);
            return;
        }
        building.setTotalFloors(perFloor.size());
        building.setRoomsPerFloor(com.mycompany.pbl.utility.HostelLayoutUtils.maxRoomsPerFloor(perFloor));
        for (int f = 0; f < perFloor.size(); f++) {
            int floorNum = f + 1;
            int roomCount = perFloor.get(f);
            for (int r = 1; r <= roomCount; r++) {
                addGeneratedRoom(building, floorNum, r);
            }
        }
        assignDefaultRoomPrices(building);
    }

    private void assignDefaultRoomPrices(Building building) {
        if (building == null) {
            return;
        }
        String buildingId = building.getBuildingId();
        for (Room room : rooms) {
            if (buildingId.equals(resolveRoomBuildingId(room))) {
                RoomPricingUtils.applyPriceFromAmenities(room);
            }
        }
    }

    private void addGeneratedRoom(Building building, int floor, int roomIndex) {
        String roomId = building.getBuildingId() + "-F" + floor + "-R" + String.format("%02d", roomIndex);
        Room room = new Room(roomId, building.getBuildingId(), floor, String.valueOf(100 + roomIndex), 2);
        room.setHostelSide(building.getHostelSide());
        room.setBuildingId(building.getBuildingId());
        rooms.add(room);
    }

    private static String normalizeHostelType(String hostelType) {
        if (hostelType == null) return null;
        String t = hostelType.trim();
        if (t.equalsIgnoreCase("boys") || t.toLowerCase().contains("boys")) return "Boys";
        if (t.equalsIgnoreCase("girls") || t.toLowerCase().contains("girls")) return "Girls";
        return null;
    }

    private static boolean adminCanManageHostelSide(AdminAccount admin, String hostelSide) {
        if (admin == null || admin.getHostelSide() == null || admin.getHostelSide().isBlank()) {
            return true;
        }
        String normalized = normalizeHostelType(hostelSide);
        if (normalized == null) {
            return false;
        }
        return normalized.equalsIgnoreCase(normalizeHostelType(admin.getHostelSide()));
    }

    private void applyHostelTypeToRooms(String buildingId, String hostelType) {
        for (Room room : rooms) {
            if (buildingId != null && buildingId.equals(room.getBuildingId())) {
                room.setHostelSide(hostelType);
            }
        }
    }

    public boolean isStudentBooked(String studentId) {
        return joinRequests.stream().anyMatch(j -> studentId.equals(j.getStudentId())
                && j.getStatus() == HostelJoinRequest.Status.BOOKED)
                || studentBookedBuilding.containsKey(studentId);
    }

    public Optional<HostelJoinRequest> getActiveStudentHostelJoin(String studentId) {
        return joinRequests.stream()
                .filter(j -> studentId.equals(j.getStudentId()) && !j.isAdminToOwner())
                .filter(j -> j.getStatus() == HostelJoinRequest.Status.PENDING
                        || j.getStatus() == HostelJoinRequest.Status.BOOKED)
                .findFirst();
    }

    public Optional<HostelJoinRequest> getPendingStudentHostelJoin(String studentId) {
        return joinRequests.stream()
                .filter(j -> studentId.equals(j.getStudentId()) && !j.isAdminToOwner())
                .filter(j -> j.getStatus() == HostelJoinRequest.Status.PENDING)
                .findFirst();
    }

    public String getBookedBuildingId(String studentId) {
        if (studentBookedBuilding.containsKey(studentId)) {
            return studentBookedBuilding.get(studentId);
        }
        return joinRequests.stream()
                .filter(j -> studentId.equals(j.getStudentId()) && j.getStatus() == HostelJoinRequest.Status.BOOKED)
                .map(HostelJoinRequest::getBuildingId)
                .findFirst().orElse(null);
    }

    public boolean canGenderRequestHostel(String gender, String buildingId) {
        return hostelJoinService.canGenderRequestHostel(gender, getBuilding(buildingId));
    }

    public boolean canStudentRequestHostel(String studentId, String buildingId) {
        boolean blocked = isStudentBooked(studentId) || getPendingStudentHostelJoin(studentId).isPresent();
        Building building = getBuilding(buildingId);
        if (!isLiveHostelForStudents(building)) {
            return false;
        }
        return hostelJoinService.canStudentRequestHostel(getStudent(studentId), building, blocked);
    }

    private String wardenForBuilding(Building building) {
        if (building == null) {
            return null;
        }
        return building.getAssignedAdminId();
    }

    public boolean sendStudentHostelRequest(String studentId, String buildingId) {
        if (!canStudentRequestHostel(studentId, buildingId)) {
            return false;
        }
        Student s = getStudent(studentId);
        Building b = getBuilding(buildingId);
        String wardenId = wardenForBuilding(b);
        if (wardenId == null || wardenId.isBlank()) {
            return false;
        }
        joinRequests.add(new HostelJoinRequest(buildingId, studentId, wardenId,
                b.getHostelSide(), false));
        persistJoinRequests();
        notifyUser(wardenId, "Student " + (s.getName() != null ? s.getName() : studentId)
                        + " requested to join " + b.getBuildingName(),
                AppNotification.Type.REQUEST);
        return true;
    }

    public boolean cancelStudentHostelRequest(String studentId, String requestId) {
        HostelJoinRequest req = joinRequests.stream()
                .filter(j -> requestId.equals(j.getRequestId()))
                .filter(j -> studentId.equals(j.getStudentId()))
                .filter(j -> j.getStatus() == HostelJoinRequest.Status.PENDING)
                .findFirst().orElse(null);
        if (req == null) {
            return false;
        }
        req.setStatus(HostelJoinRequest.Status.CANCELLED);
        persistJoinRequests();
        notifyUser(req.getAdminId(), "Student cancelled hostel join request.", AppNotification.Type.INFO);
        return true;
    }

    public List<HostelJoinRequest> getPendingStudentJoinRequests(String adminId) {
        return joinRequests.stream()
                .filter(j -> !j.isAdminToOwner() && j.getStatus() == HostelJoinRequest.Status.PENDING)
                .filter(j -> adminId.equals(j.getAdminId()))
                .collect(Collectors.toList());
    }

    public boolean wardenCanHandleStudentJoinRequest(String wardenId, String requestId) {
        if (wardenId == null || requestId == null) {
            return false;
        }
        HostelJoinRequest req = joinRequests.stream()
                .filter(j -> requestId.equals(j.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || req.getStatus() != HostelJoinRequest.Status.PENDING) {
            return false;
        }
        return wardenId.equals(req.getAdminId());
    }

    public Map<String, String> joinStudentNames(List<HostelJoinRequest> joins) {
        Map<String, String> names = new HashMap<>();
        for (HostelJoinRequest join : joins) {
            Student student = getStudent(join.getStudentId());
            names.putIfAbsent(join.getStudentId(),
                    student != null && student.getName() != null ? student.getName() : join.getStudentId());
        }
        return names;
    }

    public boolean isStudentHostelJoinApproved(String studentId) {
        return joinRequests.stream()
                .anyMatch(j -> studentId.equals(j.getStudentId())
                        && !j.isAdminToOwner()
                        && j.getStatus() == HostelJoinRequest.Status.BOOKED);
    }

    public List<Student> getBookedStudentsAwaitingRoom(String adminId) {
        Set<String> buildingIds = new HashSet<>(getBuildingIdsForAdmin(adminId));
        if (buildingIds.isEmpty()) {
            return List.of();
        }
        return students.stream()
                .filter(s -> !s.isAccountBlocked())
                .filter(s -> isStudentHostelJoinApproved(s.getStudentId()))
                .filter(s -> getPendingStudentHostelJoin(s.getStudentId()).isEmpty())
                .filter(s -> {
                    String bid = getBookedBuildingId(s.getStudentId());
                    return bid != null && buildingIds.contains(bid)
                            && (s.getAssignedRoomId() == null || s.getAssignedRoomId().isBlank());
                })
                .collect(Collectors.toList());
    }

    public List<com.mycompany.pbl.model.RoommatePair> getAcceptedRoommatePairsAwaitingRoom(String adminId) {
        Set<String> buildingIds = new HashSet<>(getBuildingIdsForAdmin(adminId));
        if (buildingIds.isEmpty()) {
            return List.of();
        }
        Set<String> seen = new HashSet<>();
        List<com.mycompany.pbl.model.RoommatePair> pairs = new ArrayList<>();
        for (RoommateRequest r : RequestManager.getAllRequests()) {
            if (r.getStatus() != RoommateRequest.Status.ACCEPTED || r.getCompatibilityScore() < 75.0) {
                continue;
            }
            addPairIfAwaitingRoom(r.getSenderId(), r.getReceiverId(), r.getCompatibilityScore(),
                    adminId, buildingIds, seen, pairs);
        }
        for (Student s : students) {
            if (s.getRoommateId() == null || s.getRoommateId().isBlank()) {
                continue;
            }
            addPairIfAwaitingRoom(s.getStudentId(), s.getRoommateId(), pairScore(s.getStudentId(), s.getRoommateId()),
                    adminId, buildingIds, seen, pairs);
        }
        return pairs;
    }

    private void addPairIfAwaitingRoom(String id1, String id2, double score, String adminId,
                                       Set<String> buildingIds, Set<String> seen,
                                       List<com.mycompany.pbl.model.RoommatePair> pairs) {
        Student s1 = getStudent(id1);
        Student s2 = getStudent(id2);
        if (s1 == null || s2 == null || !areMutualRoommates(s1, s2)) {
            return;
        }
        if (s1.getAssignedRoomId() != null && !s1.getAssignedRoomId().isBlank()) {
            return;
        }
        if (s2.getAssignedRoomId() != null && !s2.getAssignedRoomId().isBlank()) {
            return;
        }
        if (!studentAwaitingRoomInBuildings(s1, buildingIds) || !studentAwaitingRoomInBuildings(s2, buildingIds)) {
            return;
        }
        com.mycompany.pbl.model.RoommatePair pair = new com.mycompany.pbl.model.RoommatePair(
                s1.getStudentId(), s2.getStudentId(),
                s1.getName() != null ? s1.getName() : s1.getStudentId(),
                s2.getName() != null ? s2.getName() : s2.getStudentId(),
                score);
        if (seen.add(pair.pairKey())) {
            pairs.add(pair);
        }
    }

    private double pairScore(String id1, String id2) {
        for (RoommateRequest r : RequestManager.getAllRequests()) {
            if (r.getStatus() == RoommateRequest.Status.ACCEPTED
                    && ((id1.equals(r.getSenderId()) && id2.equals(r.getReceiverId()))
                    || (id2.equals(r.getSenderId()) && id1.equals(r.getReceiverId())))) {
                return r.getCompatibilityScore();
            }
        }
        Student a = getStudent(id1);
        Student b = getStudent(id2);
        if (a != null && b != null) {
            return matchingEngine.calculateCompatibility(a, b);
        }
        return 0;
    }

    private boolean studentAwaitingRoomInBuildings(Student s, Set<String> buildingIds) {
        if (s.isAccountBlocked() || !isStudentHostelJoinApproved(s.getStudentId())) {
            return false;
        }
        if (getPendingStudentHostelJoin(s.getStudentId()).isPresent()) {
            return false;
        }
        String bid = getBookedBuildingId(s.getStudentId());
        return bid != null && buildingIds.contains(bid);
    }

    public boolean isInConfirmedPairAwaitingRoom(String studentId) {
        Student s = getStudent(studentId);
        if (s == null || s.getRoommateId() == null || s.getRoommateId().isBlank()) {
            return false;
        }
        if (s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank()) {
            return false;
        }
        Student partner = getStudent(s.getRoommateId());
        return partner != null && areMutualRoommates(s, partner)
                && (partner.getAssignedRoomId() == null || partner.getAssignedRoomId().isBlank());
    }

    public boolean areMutualRoommates(Student a, Student b) {
        if (a == null || b == null || a.getRoommateId() == null || b.getRoommateId() == null) {
            return false;
        }
        return a.getStudentId().equals(b.getRoommateId()) && b.getStudentId().equals(a.getRoommateId());
    }

    public void approveStudentHostelRequest(String requestId) {
        HostelJoinRequest req = joinRequests.stream().filter(j -> requestId.equals(j.getRequestId())).findFirst().orElse(null);
        if (req == null) return;
        req.setStatus(HostelJoinRequest.Status.BOOKED);
        studentBookedBuilding.put(req.getStudentId(), req.getBuildingId());
        persistJoinRequests();
        notifyUser(req.getStudentId(), "Your hostel join request was approved!", AppNotification.Type.INFO);
    }

    public void rejectStudentHostelRequest(String requestId) {
        joinRequests.stream().filter(j -> requestId.equals(j.getRequestId())).findFirst()
                .ifPresent(j -> {
                    j.setStatus(HostelJoinRequest.Status.REJECTED);
                    notifyUser(j.getStudentId(), "Your hostel join request was rejected.", AppNotification.Type.INFO);
                });
        persistJoinRequests();
    }

    public List<RoommateMatchingEngine.StudentMatch> getSuggestedRoommates(String studentId) {
        Student target = getStudent(studentId);
        if (target == null || !isStudentBooked(studentId) || !target.isProfileCompleted()) {
            return List.of();
        }
        String buildingId = getBookedBuildingId(studentId);
        List<Student> candidates = students.stream()
                .filter(s -> !studentId.equals(s.getStudentId()))
                .filter(s -> isStudentBooked(s.getStudentId()))
                .filter(s -> buildingId != null && buildingId.equals(getBookedBuildingId(s.getStudentId())))
                .filter(s -> target.getGender() != null && target.getGender().equalsIgnoreCase(s.getGender()))
                .filter(s -> s.getRoommateId() == null || s.getRoommateId().isBlank())
                .filter(s -> s.getAssignedRoomId() == null || s.getAssignedRoomId().isBlank())
                .collect(Collectors.toList());
        return matchingEngine.findBestMatches(target, candidates, 10).stream()
                .filter(m -> m.getCompatibilityScore() >= 75.0)
                .collect(Collectors.toList());
    }

    public List<Room> getRecommendedRooms(String studentId) {
        Student s = getStudent(studentId);
        if (s == null || !s.isProfileCompleted() || !isStudentBooked(studentId)) {
            return List.of();
        }
        if (s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank()) {
            return List.of();
        }
        String buildingId = getBookedBuildingId(studentId);
        if (buildingId == null) {
            return List.of();
        }
        return rooms.stream()
                .filter(r -> buildingId.equals(resolveRoomBuildingId(r)))
                .filter(Room::isAvailable)
                .filter(r -> roomMatchesStudentPreferences(studentId, r.getRoomId()))
                .limit(12)
                .collect(Collectors.toList());
    }

    public List<RoomPreferenceRequest> getSentRoomPreferenceRequests(String studentId) {
        if (studentId == null) {
            return List.of();
        }
        return roomPreferenceRequests.stream()
                .filter(r -> studentId.equals(r.getStudentId()))
                .collect(Collectors.toList());
    }

    public boolean hasPendingRoomPreferenceRequest(String studentId, String roomId) {
        return roomPreferenceRequests.stream()
                .anyMatch(r -> studentId.equals(r.getStudentId())
                        && roomId.equals(r.getRoomId())
                        && r.getStatus() == RoomPreferenceRequest.Status.PENDING);
    }

    public boolean sendRoomPreferenceRequest(String studentId, String roomId) {
        Student s = getStudent(studentId);
        Room room = getRoom(roomId);
        if (s == null || room == null || !s.isProfileCompleted() || !isStudentBooked(studentId)) {
            return false;
        }
        if (s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank()) {
            return false;
        }
        String buildingId = getBookedBuildingId(studentId);
        if (buildingId == null || !buildingId.equals(resolveRoomBuildingId(room))) {
            return false;
        }
        if (!room.isAvailable()) {
            return false;
        }
        if (!roomMatchesStudentPreferences(studentId, roomId)) {
            return false;
        }
        if (hasPendingRoomPreferenceRequest(studentId, roomId)) {
            return false;
        }
        roomPreferenceRequests.stream()
                .filter(r -> studentId.equals(r.getStudentId())
                        && r.getStatus() == RoomPreferenceRequest.Status.PENDING)
                .forEach(r -> r.setStatus(RoomPreferenceRequest.Status.CANCELLED));
        roomPreferenceRequests.add(new RoomPreferenceRequest(studentId, s.getName(), roomId, buildingId));
        persistRoomPreferenceRequests();
        Building building = getBuilding(buildingId);
        if (building != null && building.getAssignedAdminId() != null) {
            notifyUser(building.getAssignedAdminId(),
                    s.getName() + " requested room " + roomId + ".",
                    AppNotification.Type.REQUEST);
        }
        return true;
    }

    public boolean cancelRoomPreferenceRequest(String studentId, String requestId) {
        for (RoomPreferenceRequest r : roomPreferenceRequests) {
            if (requestId.equals(r.getRequestId()) && studentId.equals(r.getStudentId())
                    && r.getStatus() == RoomPreferenceRequest.Status.PENDING) {
                r.setStatus(RoomPreferenceRequest.Status.CANCELLED);
                persistRoomPreferenceRequests();
                return true;
            }
        }
        return false;
    }

    public List<RoomPreferenceRequest> getPendingRoomPreferenceRequestsForRoom(String roomId) {
        if (roomId == null) {
            return List.of();
        }
        return roomPreferenceRequests.stream()
                .filter(r -> roomId.equals(r.getRoomId()))
                .filter(r -> r.getStatus() == RoomPreferenceRequest.Status.PENDING)
                .collect(Collectors.toList());
    }

    public List<RoomPreferenceRequest> getPendingRoomPreferenceRequestsForAdmin(String adminId) {
        Set<String> buildingIds = buildings.stream()
                .filter(b -> adminId != null && adminId.equals(b.getAssignedAdminId()))
                .map(Building::getBuildingId)
                .collect(Collectors.toSet());
        return roomPreferenceRequests.stream()
                .filter(r -> r.getStatus() == RoomPreferenceRequest.Status.PENDING)
                .filter(r -> buildingIds.contains(r.getBuildingId()))
                .collect(Collectors.toList());
    }

    private void resolveRoomPreferenceRequestsOnAssign(String studentId, String roomId) {
        boolean changed = false;
        for (RoomPreferenceRequest r : roomPreferenceRequests) {
            if (!studentId.equals(r.getStudentId())
                    || r.getStatus() != RoomPreferenceRequest.Status.PENDING) {
                continue;
            }
            if (roomId.equals(r.getRoomId())) {
                r.setStatus(RoomPreferenceRequest.Status.APPROVED);
            } else {
                r.setStatus(RoomPreferenceRequest.Status.DECLINED);
            }
            changed = true;
        }
        if (changed) {
            persistRoomPreferenceRequests();
        }
    }

    public boolean sendRoommateRequest(String senderId, String receiverId) {
        if (!isStudentBooked(senderId) || !isStudentBooked(receiverId)) {
            return false;
        }
        if (!getBookedBuildingId(senderId).equals(getBookedBuildingId(receiverId))) {
            return false;
        }
        Student sender = getStudent(senderId);
        Student receiver = getStudent(receiverId);
        if (sender == null || receiver == null) {
            return false;
        }
        if (sender.getRoommateId() != null && !sender.getRoommateId().isBlank()) {
            return false;
        }
        if (receiver.getRoommateId() != null && !receiver.getRoommateId().isBlank()) {
            return false;
        }
        if (sender.getAssignedRoomId() != null || receiver.getAssignedRoomId() != null) {
            return false;
        }
        if (RequestManager.findPendingBetween(senderId, receiverId) != null
                || RequestManager.findPendingBetween(receiverId, senderId) != null) {
            return false;
        }
        double score = matchingEngine.calculateCompatibility(sender, receiver);
        if (score < 75.0) {
            return false;
        }
        RequestManager.sendRequest(senderId, receiverId, sender.getName(), score);
        persistRoommateRequests();
        notifyUser(receiverId, sender.getName() + " sent you a roommate request (" + (int) score + "% match).",
                AppNotification.Type.ROOMMATE);
        return true;
    }

    public boolean cancelRoommateRequest(String senderId, String receiverId) {
        if (RequestManager.cancelPendingSent(senderId, receiverId)) {
            persistRoommateRequests();
            notifyUser(receiverId, "A roommate request was cancelled.", AppNotification.Type.INFO);
            return true;
        }
        return false;
    }

    public List<RoommateRequest> getIncomingRoommateRequests(String studentId) {
        return RequestManager.getIncomingRequests(studentId);
    }

    public List<RoommateRequest> getSentRoommateRequests(String studentId) {
        return RequestManager.getSentRequests(studentId);
    }

    public void acceptRoommateRequest(RoommateRequest request) {
        if (request == null || request.getStatus() != RoommateRequest.Status.PENDING) {
            return;
        }
        if (request.getCompatibilityScore() < 75.0) {
            return;
        }
        Student sender = getStudent(request.getSenderId());
        Student receiver = getStudent(request.getReceiverId());
        if (sender == null || receiver == null) {
            return;
        }
        RequestManager.acceptRequest(request);
        linkRoommatePair(sender, receiver);
        persistRoommateRequests();
        persistStudents();
        notifyUser(request.getSenderId(), "Your roommate request was accepted. You are paired — warden will assign a room.",
                AppNotification.Type.ROOMMATE);
        notifyUser(request.getReceiverId(), "You accepted a roommate request. You are paired with "
                + sender.getName() + " — warden will assign a room.", AppNotification.Type.ROOMMATE);
        String buildingId = getBookedBuildingId(sender.getStudentId());
        if (buildingId != null) {
            Building building = getBuilding(buildingId);
            if (building != null && building.getAssignedAdminId() != null) {
                notifyUser(building.getAssignedAdminId(),
                        "New roommate pair: " + sender.getName() + " + " + receiver.getName()
                                + " (" + (int) request.getCompatibilityScore() + "%) — assign them one room.",
                        AppNotification.Type.REQUEST);
            }
        }
    }

    private void linkRoommatePair(Student a, Student b) {
        a.setRoommateId(b.getStudentId());
        b.setRoommateId(a.getStudentId());
    }

    public void declineRoommateRequest(RoommateRequest request) {
        RequestManager.declineRequest(request);
        persistRoommateRequests();
    }

    public boolean assignRoomToPair(String student1Id, String student2Id, String roomId) {
        Student s1 = getStudent(student1Id);
        Student s2 = getStudent(student2Id);
        Room room = getRoom(roomId);
        if (s1 == null || s2 == null || room == null || !areMutualRoommates(s1, s2)) {
            return false;
        }
        if (!room.canAccommodate(2) || !room.isAvailableFor(s1) || !room.isAvailableFor(s2)) {
            return false;
        }
        if (!roomMatchesStudentPreferences(student1Id, roomId) || !roomMatchesStudentPreferences(student2Id, roomId)) {
            return false;
        }
        if (!isStudentHostelJoinApproved(s1.getStudentId()) || !isStudentHostelJoinApproved(s2.getStudentId())) {
            return false;
        }
        String bookedBuilding = getBookedBuildingId(s1.getStudentId());
        if (bookedBuilding == null || !bookedBuilding.equals(getBookedBuildingId(s2.getStudentId()))
                || !bookedBuilding.equals(resolveRoomBuildingId(room))) {
            return false;
        }
        if (!room.addOccupant(s1.getStudentId())) {
            return false;
        }
        if (!room.addOccupant(s2.getStudentId())) {
            room.removeOccupant(s1.getStudentId());
            return false;
        }
        s1.setAssignedRoomId(roomId);
        s2.setAssignedRoomId(roomId);
        double roomDue = roomFeeDue(room);
        s1.setHostelFeeDue(roomDue);
        s2.setHostelFeeDue(roomDue);
        s1.setAssignmentStatus("assigned");
        s2.setAssignmentStatus("assigned");
        bookingStatus.put(s1.getStudentId(), BookingStatus.ASSIGNED);
        bookingStatus.put(s2.getStudentId(), BookingStatus.ASSIGNED);
        resolveRoomPreferenceRequestsOnAssign(s1.getStudentId(), roomId);
        resolveRoomPreferenceRequestsOnAssign(s2.getStudentId(), roomId);
        persistRooms();
        persistStudents();
        notifyUser(s1.getStudentId(), "Room " + roomId + " assigned with your roommate. Please accept and pay.",
                AppNotification.Type.ROOM);
        notifyUser(s2.getStudentId(), "Room " + roomId + " assigned with your roommate. Please accept and pay.",
                AppNotification.Type.ROOM);
        return true;
    }

    public BookingStatus getBookingStatus(String studentId) {
        Student s = getStudent(studentId);
        BookingStatus resolved = resolveBookingStatus(s);
        if (resolved != BookingStatus.NONE) {
            return resolved;
        }
        return bookingStatus.getOrDefault(studentId, BookingStatus.NONE);
    }

    public boolean assignRoom(String studentId, String roomId) {
        Student s = getStudent(studentId);
        Room room = getRoom(roomId);
        if (s == null || room == null || !room.isAvailableFor(s)) {
            return false;
        }
        if (!roomMatchesStudentPreferences(studentId, roomId)) {
            return false;
        }
        if (!isStudentHostelJoinApproved(studentId) || getPendingStudentHostelJoin(studentId).isPresent()) {
            return false;
        }
        String bookedBuilding = getBookedBuildingId(studentId);
        if (bookedBuilding == null || !bookedBuilding.equals(resolveRoomBuildingId(room))) {
            return false;
        }
        if (!room.addOccupant(studentId)) {
            return false;
        }
        s.setAssignedRoomId(roomId);
        s.setHostelFeeDue(roomFeeDue(room));
        s.setAssignmentStatus("assigned");
        bookingStatus.put(studentId, BookingStatus.ASSIGNED);
        resolveRoomPreferenceRequestsOnAssign(studentId, roomId);
        persistRooms();
        persistStudents();
        notifyUser(studentId, "Room " + roomId + " assigned. Please accept and pay.", AppNotification.Type.ROOM);
        return true;
    }

    private double roomFeeDue(Room room) {
        if (room == null) {
            return 0.0;
        }
        String buildingId = resolveRoomBuildingId(room);
        Building building = getBuilding(buildingId);
        return RoomPreferenceUtils.estimateMonthlyCostPerStudent(room, building, countRoomsInBuilding(buildingId));
    }

    public boolean updateRoomAmenities(String adminId, String roomId,
                                       boolean hasAC, boolean hasAttachedBathroom,
                                       boolean hasWifi, boolean hasFurnished,
                                       boolean hasKitchen, boolean hasLaundry) {
        if (!adminOwnsRoom(adminId, roomId)) {
            return false;
        }
        Room room = getRoom(roomId);
        if (room == null) {
            return false;
        }
        room.setHasAC(hasAC);
        room.setHasAttachedBathroom(hasAttachedBathroom);
        room.setHasWifi(hasWifi);
        room.setHasFurnished(hasFurnished);
        room.setHasKitchen(hasKitchen);
        room.setHasLaundry(hasLaundry);
        RoomPricingUtils.applyPriceFromAmenities(room);
        persistRooms();
        return true;
    }

    public void acceptRoom(String studentId) {
        Student s = getStudent(studentId);
        if (s == null) {
            return;
        }
        bookingStatus.put(studentId, BookingStatus.ACCEPTED);
        s.setAssignmentStatus("accepted");
        persistStudents();
    }

    public void recordPayment(String studentId, double amount) {
        recordPayment(studentId, amount, null, null);
    }

    public void recordPayment(String studentId, double amount, String paymentMethod) {
        recordPayment(studentId, amount, paymentMethod, null);
    }

    public boolean recordPayment(String studentId, double amount, String paymentMethod, String feeMonth) {
        Student s = getStudent(studentId);
        if (s == null) return false;

        double resolvedAmount = Math.max(0.0, amount);
        if (resolvedAmount <= 0.0) {
            return false;
        }

        String month = normalizeFeeMonth(feeMonth);
        if (hasStudentRoomPaymentForMonth(studentId, month)) {
            return false;
        }

        s.recordHostelPayment(resolvedAmount);
        if (paymentMethod != null && !paymentMethod.isBlank()) {
            s.setPaymentMethod(paymentMethod.trim());
        }
        s.setLastPaymentDate(LocalDate.now().toString());

        if (s.getOutstandingBalance() <= 0.01) {
            bookingStatus.put(studentId, BookingStatus.PAID);
            bookingStatus.put(studentId, BookingStatus.CONFIRMED);
            s.setPaymentVerified(true);
            s.setAssignmentStatus("confirmed");
            PaymentRecord record = new PaymentRecord(studentId, resolvedAmount, PaymentRecord.Kind.STUDENT_ROOM);
            record.setRoomId(s.getAssignedRoomId());
            record.setPaymentMethod(paymentMethod);
            record.setFeeMonth(month);
            record.setStatus(PaymentRecord.Status.CONFIRMED);
            payments.add(0, record);
            paymentJpa.save(record);
            notifyUser(studentId,
                    "Payment confirmed for " + formatFeeMonthLabel(month) + ". Received "
                            + String.format("%.2f", resolvedAmount) + ". Booking complete!",
                    AppNotification.Type.PAYMENT);
        } else {
            bookingStatus.put(studentId, BookingStatus.PAID);
            PaymentRecord record = new PaymentRecord(studentId, resolvedAmount, PaymentRecord.Kind.STUDENT_ROOM);
            record.setRoomId(s.getAssignedRoomId());
            record.setPaymentMethod(paymentMethod);
            record.setFeeMonth(month);
            record.setStatus(PaymentRecord.Status.PAID);
            payments.add(0, record);
            paymentJpa.save(record);
            notifyUser(studentId,
                    "Payment of " + String.format("%.2f", resolvedAmount) + " for "
                            + formatFeeMonthLabel(month) + " recorded. Remaining balance: "
                            + String.format("%.2f", s.getOutstandingBalance()),
                    AppNotification.Type.PAYMENT);
        }
        persistStudents();
        return true;
    }

    public void leaveRoom(String studentId) {
        Student s = getStudent(studentId);
        if (s == null) {
            return;
        }
        releaseRoomOccupancy(s);
        s.setAssignedRoomId(null);
        s.setRoommateId(null);
        s.setAssignmentStatus("left");
        s.setPaymentVerified(false);
        markStudentHostelMembershipLeft(studentId);
        studentBookedBuilding.remove(studentId);
        saveStudent(s);
        persistRooms();
        persistJoinRequests();
    }

    public boolean blockStudentByWarden(String wardenId, String studentId) {
        if (wardenId == null || studentId == null) {
            return false;
        }
        if (!wardenManagesStudent(wardenId, studentId)) {
            return false;
        }
        Student s = getStudent(studentId);
        if (s == null || s.isAccountBlocked()) {
            return false;
        }
        blockStudentAccount(studentId, "Blocked by warden.", true);
        return true;
    }

    public boolean wardenManagesStudent(String wardenId, String studentId) {
        return getStudentsForAdmin(wardenId).stream()
                .anyMatch(s -> studentId.equals(s.getStudentId()));
    }

    private void blockStudentAccount(String studentId, String reason, boolean notifyStudent) {
        Student s = getStudent(studentId);
        if (s == null) {
            return;
        }
        releaseRoomOccupancy(s);
        s.setAccountBlocked(true);
        s.setBlockReason(reason);
        s.setBlockedAt(LocalDateTime.now().toString());
        s.setAssignmentStatus("blocked");
        s.setPaymentVerified(false);
        blockedStudents.add(studentId);
        saveStudent(s);
        persistRooms();
        if (notifyStudent) {
            notifyUser(studentId,
                    "Your account was blocked. Open the blocked page and request your warden to unblock you.",
                    AppNotification.Type.INFO);
        } else {
            notifyUser(studentId,
                    "Your account was blocked after leaving the hostel. Request your warden to unblock you.",
                    AppNotification.Type.INFO);
        }
    }

    private void releaseRoomOccupancy(Student s) {
        String roomId = s.getAssignedRoomId();
        if (roomId != null && !roomId.isBlank()) {
            Room room = getRoom(roomId);
            if (room != null) {
                room.removeOccupant(s.getStudentId());
            }
            s.setLastLeftRoomId(roomId);
        }
    }

    public boolean submitHostelReview(String studentId, String hostelId, int rating, String comment) {
        Student s = getStudent(studentId);
        Building b = getBuilding(hostelId);
        if (s == null || b == null || rating < 1 || rating > 5) {
            return false;
        }
        if (!canStudentReviewHostel(studentId, hostelId)) {
            return false;
        }
        String text = comment != null ? comment.trim() : "";
        HostelReview review = new HostelReview(studentId,
                s.getName() != null ? s.getName() : studentId,
                hostelId, b.getBuildingName(), rating, text);
        hostelReviews.add(review);
        reviewJpa.save(review);
        notifyUser(b.getOwnerId(), "New review (" + rating + "/5) for " + b.getBuildingName(),
                AppNotification.Type.INFO);
        if (b.getAssignedAdminId() != null && !b.getAssignedAdminId().isBlank()) {
            notifyUser(b.getAssignedAdminId(), "New review (" + rating + "/5) for " + b.getBuildingName(),
                    AppNotification.Type.INFO);
        }
        return true;
    }

    public String getAssignedHostelIdForStudent(String studentId) {
        Student s = getStudent(studentId);
        if (s == null || s.getAssignedRoomId() == null || s.getAssignedRoomId().isBlank()) {
            return null;
        }
        return getBuildingIdForRoom(s.getAssignedRoomId());
    }

    public boolean canStudentReviewHostel(String studentId, String hostelId) {
        if (studentId == null || hostelId == null || hasStudentReviewedHostel(studentId, hostelId)) {
            return false;
        }
        String assignedHostel = getAssignedHostelIdForStudent(studentId);
        if (assignedHostel != null && assignedHostel.equals(hostelId)) {
            return true;
        }
        Student s = getStudent(studentId);
        if (s != null && s.isAccountBlocked() && s.getLastLeftRoomId() != null && !s.getLastLeftRoomId().isBlank()) {
            String leftHostel = getBuildingIdForRoom(s.getLastLeftRoomId());
            return hostelId.equals(leftHostel);
        }
        return false;
    }

    public boolean hasStudentReviewedHostel(String studentId, String hostelId) {
        if (studentId == null || hostelId == null) {
            return false;
        }
        return hostelReviews.stream()
                .anyMatch(r -> studentId.equals(r.getStudentId()) && hostelId.equals(r.getHostelId()));
    }

    public List<HostelReview> getHostelReviews(String hostelId) {
        return hostelReviews.stream()
                .filter(r -> hostelId.equals(r.getHostelId()))
                .sorted((a, b) -> {
                    if (a.getCreatedAt() == null || b.getCreatedAt() == null) {
                        return 0;
                    }
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .collect(Collectors.toList());
    }

    public double getHostelAverageRating(String hostelId) {
        List<HostelReview> reviews = getHostelReviews(hostelId);
        if (reviews.isEmpty()) {
            return 0;
        }
        return reviews.stream().mapToInt(HostelReview::getRating).average().orElse(0);
    }

    public int getHostelReviewCount(String hostelId) {
        return getHostelReviews(hostelId).size();
    }

    public String getPendingReviewHostelId(String studentId) {
        Student s = getStudent(studentId);
        if (s == null || !s.isAccountBlocked()) {
            return null;
        }
        String hostelId = getAssignedHostelIdForStudent(studentId);
        if (hostelId == null && s.getLastLeftRoomId() != null && !s.getLastLeftRoomId().isBlank()) {
            hostelId = getBuildingIdForRoom(s.getLastLeftRoomId());
        }
        if (hostelId == null || !canStudentReviewHostel(studentId, hostelId)) {
            return null;
        }
        return hostelId;
    }

    public List<HostelReview> getAllHostelReviews() {
        return hostelReviews.stream()
                .sorted((a, b) -> {
                    if (a.getCreatedAt() == null || b.getCreatedAt() == null) {
                        return 0;
                    }
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .collect(Collectors.toList());
    }

    public Map<String, Double> getHostelAverageRatings(Iterable<String> hostelIds) {
        Map<String, Double> map = new HashMap<>();
        if (hostelIds == null) {
            return map;
        }
        for (String hostelId : hostelIds) {
            map.put(hostelId, getHostelAverageRating(hostelId));
        }
        return map;
    }

    public Map<String, Integer> getHostelReviewCounts(Iterable<String> hostelIds) {
        Map<String, Integer> map = new HashMap<>();
        if (hostelIds == null) {
            return map;
        }
        for (String hostelId : hostelIds) {
            map.put(hostelId, getHostelReviewCount(hostelId));
        }
        return map;
    }

    public boolean makeWardenHostelPayment(String wardenEmail, String hostelId, double amount, String paymentMethod) {
        return makeWardenHostelPayment(wardenEmail, hostelId, amount, paymentMethod, null);
    }

    public boolean makeWardenHostelPayment(String wardenEmail, String hostelId, double amount,
                                           String paymentMethod, String feeMonth) {
        Building b = getBuilding(hostelId);
        AdminAccount warden = findAdminByEmail(wardenEmail);
        if (b == null || warden == null || amount <= 0) {
            return false;
        }
        String month = normalizeFeeMonth(feeMonth);
        if (hasWardenHostelPaymentForMonth(wardenEmail, hostelId, month)) {
            return false;
        }
        double resolved = amount > 0 ? amount : (b.getRentPerMonth() > 0 ? b.getRentPerMonth() : 25000.0);
        double ownerShare = resolved * 0.20;
        double adminShare = resolved * 0.80;
        PaymentRecord record = new PaymentRecord(wardenEmail, resolved, PaymentRecord.Kind.WARDEN_HOSTEL);
        record.setHostelId(hostelId);
        record.setAdminShare(adminShare);
        record.setOwnerShare(ownerShare);
        record.setOwnerId(b.getOwnerId());
        record.setPaymentMethod(paymentMethod);
        record.setFeeMonth(month);
        record.setStatus(PaymentRecord.Status.CONFIRMED);
        payments.add(0, record);
        paymentJpa.save(record);
        notifyUser(wardenEmail, "Monthly hostel rent for " + formatFeeMonthLabel(month)
                        + ": PKR " + String.format("%.2f", resolved) + " paid.",
                AppNotification.Type.PAYMENT);
        if (b.getOwnerId() != null) {
            notifyUser(b.getOwnerId(), "Owner share PKR " + String.format("%.2f", ownerShare) + " (20%) from warden rent.",
                    AppNotification.Type.PAYMENT);
        }
        notifyUser("admin@syncstay.com", "Platform share PKR " + String.format("%.2f", adminShare) + " (80%) from warden rent.",
                AppNotification.Type.PAYMENT);
        return true;
    }

    public List<PaymentRecord> getStudentRoomPaymentHistory(String studentId) {
        return payments.stream()
                .filter(p -> studentId.equals(p.getUserId()))
                .filter(p -> p.getKind() == PaymentRecord.Kind.STUDENT_ROOM)
                .sorted((a, b) -> {
                    LocalDateTime ta = a.getTimestamp() != null ? a.getTimestamp() : LocalDateTime.MIN;
                    LocalDateTime tb = b.getTimestamp() != null ? b.getTimestamp() : LocalDateTime.MIN;
                    return tb.compareTo(ta);
                })
                .collect(Collectors.toList());
    }

    public List<PaymentRecord> getWardenHostelPaymentHistory(String wardenEmail) {
        return payments.stream()
                .filter(p -> wardenEmail.equals(p.getUserId()))
                .filter(p -> p.getKind() == PaymentRecord.Kind.WARDEN_HOSTEL)
                .sorted((a, b) -> {
                    LocalDateTime ta = a.getTimestamp() != null ? a.getTimestamp() : LocalDateTime.MIN;
                    LocalDateTime tb = b.getTimestamp() != null ? b.getTimestamp() : LocalDateTime.MIN;
                    return tb.compareTo(ta);
                })
                .collect(Collectors.toList());
    }

    public boolean hasStudentRoomPaymentForMonth(String studentId, String feeMonth) {
        String month = normalizeFeeMonth(feeMonth);
        return payments.stream()
                .anyMatch(p -> studentId.equals(p.getUserId())
                        && p.getKind() == PaymentRecord.Kind.STUDENT_ROOM
                        && month.equals(p.getFeeMonth()));
    }

    public boolean hasWardenHostelPaymentForMonth(String wardenEmail, String hostelId, String feeMonth) {
        String month = normalizeFeeMonth(feeMonth);
        return payments.stream()
                .anyMatch(p -> wardenEmail.equals(p.getUserId())
                        && p.getKind() == PaymentRecord.Kind.WARDEN_HOSTEL
                        && hostelId.equals(p.getHostelId())
                        && month.equals(p.getFeeMonth()));
    }

    private String normalizeFeeMonth(String feeMonth) {
        if (feeMonth == null || feeMonth.isBlank()) {
            return YearMonth.now().toString();
        }
        String trimmed = feeMonth.trim();
        if (trimmed.matches("\\d{4}-\\d{2}")) {
            return trimmed;
        }
        return YearMonth.now().toString();
    }

    private String formatFeeMonthLabel(String feeMonth) {
        try {
            return YearMonth.parse(feeMonth).format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"));
        } catch (Exception e) {
            return feeMonth;
        }
    }

    public List<PaymentRecord> getPaymentsForUser(String userId) {
        return payments.stream()
                .filter(p -> userId.equals(p.getUserId()) || userId.equals(p.getOwnerId()))
                .collect(Collectors.toList());
    }

    public List<PaymentRecord> getAllPayments() {
        return new ArrayList<>(payments);
    }

    public boolean wardenUnblockStudent(String wardenId, String studentId) {
        if (!wardenManagesStudent(wardenId, studentId)) {
            return false;
        }
        Student s = getStudent(studentId);
        if (s == null || !s.isAccountBlocked()) {
            return false;
        }
        releaseAccountBlock(s);
        unblockRequests.stream()
                .filter(u -> studentId.equals(u.getStudentId()) && u.getStatus() == UnblockRequest.Status.PENDING)
                .forEach(u -> u.setStatus(UnblockRequest.Status.APPROVED));
        persistUnblockRequests();
        notifyUser(studentId, "Your account has been unblocked.", AppNotification.Type.INFO);
        return true;
    }

    private void releaseAccountBlock(Student s) {
        s.setAccountBlocked(false);
        s.setBlockReason(null);
        s.setBlockedAt(null);
        if ("blocked".equalsIgnoreCase(s.getAssignmentStatus())) {
            s.setAssignmentStatus(s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank()
                    ? "assigned" : "none");
        }
        blockedStudents.remove(s.getStudentId());
        saveStudent(s);
    }

    public boolean removeStudentFromHostel(String adminId, String studentId) {
        if (adminId == null || studentId == null || !wardenManagesStudent(adminId, studentId)) {
            return false;
        }
        Student s = getStudent(studentId);
        if (s == null) {
            return false;
        }
        releaseRoomOccupancy(s);
        s.setAssignedRoomId(null);
        s.setRoommateId(null);
        s.setAssignmentStatus("none");
        cancelStudentHostelMembership(studentId);
        studentBookedBuilding.remove(studentId);
        saveStudent(s);
        persistRooms();
        persistJoinRequests();
        return true;
    }

    private void clearStudentRoom(Student s) {
        String roomId = s.getAssignedRoomId();
        if (roomId != null && !roomId.isBlank()) {
            Room room = getRoom(roomId);
            if (room != null) {
                room.removeOccupant(s.getStudentId());
            }
            s.setAssignedRoomId(null);
            s.setRoommateId(null);
        }
    }

    private void cancelStudentHostelMembership(String studentId) {
        for (HostelJoinRequest j : joinRequests) {
            if (studentId.equals(j.getStudentId()) && !j.isAdminToOwner()
                    && (j.getStatus() == HostelJoinRequest.Status.PENDING
                    || j.getStatus() == HostelJoinRequest.Status.BOOKED)) {
                j.setStatus(HostelJoinRequest.Status.CANCELLED);
            }
        }
    }

    private void markStudentHostelMembershipLeft(String studentId) {
        for (HostelJoinRequest j : joinRequests) {
            if (studentId.equals(j.getStudentId()) && !j.isAdminToOwner()
                    && j.getStatus() == HostelJoinRequest.Status.BOOKED) {
                j.setStatus(HostelJoinRequest.Status.LEFT);
            }
        }
    }

    public String resolveWardenForStudent(String studentId) {
        String buildingId = getBookedBuildingId(studentId);
        if (buildingId == null) {
            buildingId = joinRequests.stream()
                    .filter(j -> studentId.equals(j.getStudentId()) && !j.isAdminToOwner())
                    .filter(j -> j.getStatus() == HostelJoinRequest.Status.BOOKED
                            || j.getStatus() == HostelJoinRequest.Status.LEFT)
                    .map(HostelJoinRequest::getBuildingId)
                    .filter(id -> id != null && !id.isBlank())
                    .findFirst()
                    .orElse(null);
        }
        if (buildingId == null) {
            Student s = getStudent(studentId);
            if (s != null && s.getLastLeftRoomId() != null && !s.getLastLeftRoomId().isBlank()) {
                buildingId = getBuildingIdForRoom(s.getLastLeftRoomId());
            }
        }
        if (buildingId == null) {
            return joinRequests.stream()
                    .filter(j -> studentId.equals(j.getStudentId()) && !j.isAdminToOwner())
                    .filter(j -> j.getStatus() == HostelJoinRequest.Status.BOOKED
                            || j.getStatus() == HostelJoinRequest.Status.LEFT)
                    .map(HostelJoinRequest::getAdminId)
                    .filter(id -> id != null && !id.isBlank())
                    .findFirst()
                    .orElse(null);
        }
        Building building = getBuilding(buildingId);
        if (building == null || building.getAssignedAdminId() == null || building.getAssignedAdminId().isBlank()) {
            return null;
        }
        return building.getAssignedAdminId();
    }

    public boolean hasPendingUnblockRequest(String studentId) {
        return unblockRequests.stream()
                .anyMatch(u -> studentId.equals(u.getStudentId())
                        && u.getStatus() == UnblockRequest.Status.PENDING);
    }

    public void submitUnblockRequest(String studentId, String reason) {
        if (hasPendingUnblockRequest(studentId)) {
            return;
        }
        Student s = getStudent(studentId);
        UnblockRequest req = new UnblockRequest(studentId, reason);
        if (s != null) {
            req.setStudentName(s.getName());
        }
        String wardenId = resolveWardenForStudent(studentId);
        req.setWardenId(wardenId);
        req.setTargetRole("warden");
        unblockRequests.add(req);
        unblockJpa.save(req);
        if (wardenId != null && !wardenId.isBlank()) {
            notifyUser(wardenId, "Unblock request from "
                            + (s != null && s.getName() != null ? s.getName() : studentId),
                    AppNotification.Type.REQUEST);
        }
    }

    public List<UnblockRequest> getPendingUnblockRequests() {
        return unblockRequests.stream()
                .filter(u -> u.getStatus() == UnblockRequest.Status.PENDING)
                .collect(Collectors.toList());
    }

    public List<UnblockRequest> getPendingUnblockRequestsForWarden(String wardenId) {
        if (wardenId == null) {
            return List.of();
        }
        return unblockRequests.stream()
                .filter(u -> u.getStatus() == UnblockRequest.Status.PENDING)
                .filter(u -> wardenId.equals(u.getWardenId())
                        || (u.getWardenId() == null && wardenId.equals(resolveWardenForStudent(u.getStudentId()))))
                .collect(Collectors.toList());
    }

    public boolean wardenCanHandleUnblockRequest(String wardenId, String requestId) {
        if (wardenId == null || requestId == null) {
            return false;
        }
        UnblockRequest req = unblockRequests.stream()
                .filter(u -> requestId.equals(u.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || req.getStatus() != UnblockRequest.Status.PENDING) {
            return false;
        }
        if (wardenId.equals(req.getWardenId())) {
            return true;
        }
        return req.getWardenId() == null && wardenId.equals(resolveWardenForStudent(req.getStudentId()));
    }

    public void approveUnblock(String requestId) {
        unblockRequests.stream().filter(u -> requestId.equals(u.getRequestId())).findFirst()
                .ifPresent(u -> {
                    u.setStatus(UnblockRequest.Status.APPROVED);
                    Student s = getStudent(u.getStudentId());
                    if (s != null) {
                        releaseAccountBlock(s);
                    } else {
                        blockedStudents.remove(u.getStudentId());
                    }
                    unblockJpa.save(u);
                    notifyUser(u.getStudentId(), "Your account has been unblocked.", AppNotification.Type.INFO);
                });
    }

    public void rejectUnblock(String requestId) {
        unblockRequests.stream().filter(u -> requestId.equals(u.getRequestId())).findFirst()
                .ifPresent(u -> {
                    u.setStatus(UnblockRequest.Status.REJECTED);
                    unblockJpa.save(u);
                    notifyUser(u.getStudentId(), "Your unblock request was rejected.",
                            AppNotification.Type.INFO);
                });
    }

    public boolean isOwnerBlocked(String ownerIdOrEmail) {
        OwnerAccount owner = getOwnerAccount(ownerIdOrEmail);
        return owner != null && owner.isAccountBlocked();
    }

    public boolean isWardenBlocked(String wardenIdOrEmail) {
        AdminAccount warden = getWardenAccount(wardenIdOrEmail);
        return warden != null && warden.isAccountBlocked();
    }

    public OwnerAccount getOwnerAccount(String ownerIdOrEmail) {
        OwnerAccount owner = findOwnerById(ownerIdOrEmail);
        return owner != null ? owner : findOwnerByEmail(ownerIdOrEmail);
    }

    public AdminAccount getWardenAccount(String wardenIdOrEmail) {
        return resolveAdmin(wardenIdOrEmail);
    }

    public boolean blockOwnerByAdmin(String ownerId, String reason) {
        OwnerAccount owner = getOwnerAccount(ownerId);
        if (owner == null || owner.isAccountBlocked()) {
            return false;
        }
        owner.setAccountBlocked(true);
        owner.setBlockReason(reason != null && !reason.isBlank()
                ? reason.trim() : "Blocked by platform admin.");
        owner.setBlockedAt(LocalDateTime.now().toString());
        persistOwners();
        notifyUser(owner.getOwnerId(),
                "Your owner account was blocked. Open the blocked page and request platform admin to unblock you.",
                AppNotification.Type.INFO);
        return true;
    }

    public boolean unblockOwnerByAdmin(String ownerId) {
        OwnerAccount owner = getOwnerAccount(ownerId);
        if (owner == null || !owner.isAccountBlocked()) {
            return false;
        }
        releaseOwnerBlock(owner);
        resolvePendingUnblockRequestsForUser(owner.getOwnerId());
        notifyUser(owner.getOwnerId(), "Your account has been unblocked.", AppNotification.Type.INFO);
        return true;
    }

    private void releaseOwnerBlock(OwnerAccount owner) {
        owner.setAccountBlocked(false);
        owner.setBlockReason(null);
        owner.setBlockedAt(null);
        persistOwners();
    }

    public boolean blockWardenByOwner(String ownerEmail, String wardenEmail, String reason) {
        if (ownerEmail == null || wardenEmail == null || isOwnerBlocked(ownerEmail)) {
            return false;
        }
        AdminAccount warden = findAdminByEmail(wardenEmail);
        if (warden == null || !ownerEmail.equalsIgnoreCase(warden.getManagedByOwnerId())) {
            return false;
        }
        if (warden.isAccountBlocked()) {
            return true;
        }
        warden.setAccountBlocked(true);
        warden.setBlockReason(reason != null && !reason.isBlank()
                ? reason.trim() : "Blocked by hostel owner.");
        warden.setBlockedAt(LocalDateTime.now().toString());
        clearWardenAssignments(warden);
        persistAdmins();
        persistBuildings();
        notifyUser(warden.getEmail(),
                "Your warden account was blocked. Open the blocked page and request your owner to unblock you.",
                AppNotification.Type.INFO);
        notifyUser(ownerEmail, "Warden " + warden.getDisplayName() + " was blocked and unassigned from hostels.",
                AppNotification.Type.INFO);
        return true;
    }

    public boolean unblockWardenByOwner(String ownerEmail, String wardenEmail) {
        if (ownerEmail == null || wardenEmail == null) {
            return false;
        }
        AdminAccount warden = findAdminByEmail(wardenEmail);
        if (warden == null || !ownerEmail.equalsIgnoreCase(warden.getManagedByOwnerId())) {
            return false;
        }
        if (!warden.isAccountBlocked()) {
            return true;
        }
        releaseWardenBlock(warden);
        resolvePendingUnblockRequestsForUser(warden.getEmail());
        notifyUser(warden.getEmail(), "Your account has been unblocked. Your owner can assign you to a hostel again.",
                AppNotification.Type.INFO);
        return true;
    }

    private void releaseWardenBlock(AdminAccount warden) {
        warden.setAccountBlocked(false);
        warden.setBlockReason(null);
        warden.setBlockedAt(null);
        persistAdmins();
    }

    private void clearWardenAssignments(AdminAccount warden) {
        String wardenKey = warden.getEmail();
        if (wardenKey == null) {
            return;
        }
        for (Building building : buildings) {
            if (adminKeysMatch(wardenKey, building.getAssignedAdminId())) {
                building.setAssignedAdminId(null);
            }
        }
    }

    private boolean adminKeysMatch(String adminKey, String otherAdminId) {
        if (adminKey == null || otherAdminId == null) {
            return false;
        }
        if (adminKey.equalsIgnoreCase(otherAdminId)) {
            return true;
        }
        AdminAccount left = resolveAdmin(adminKey);
        AdminAccount right = resolveAdmin(otherAdminId);
        return left != null && right != null
                && left.getEmail() != null
                && left.getEmail().equalsIgnoreCase(right.getEmail());
    }

    private void resolvePendingUnblockRequestsForUser(String userId) {
        boolean changed = false;
        for (UnblockRequest u : unblockRequests) {
            if (userId.equals(u.getStudentId()) && u.getStatus() == UnblockRequest.Status.PENDING) {
                u.setStatus(UnblockRequest.Status.APPROVED);
                unblockJpa.save(u);
                changed = true;
            }
        }
        if (changed) {
            persistUnblockRequests();
        }
    }

    public void submitWardenUnblockRequest(String wardenEmail, String reason) {
        if (hasPendingUnblockRequest(wardenEmail)) {
            return;
        }
        AdminAccount warden = findAdminByEmail(wardenEmail);
        if (warden == null || !warden.isAccountBlocked()) {
            return;
        }
        UnblockRequest req = new UnblockRequest(wardenEmail, reason);
        req.setStudentName(warden.getDisplayName());
        req.setTargetRole("owner");
        req.setWardenId(warden.getManagedByOwnerId());
        unblockRequests.add(req);
        unblockJpa.save(req);
        if (warden.getManagedByOwnerId() != null) {
            notifyUser(warden.getManagedByOwnerId(),
                    "Unblock request from warden " + warden.getDisplayName(),
                    AppNotification.Type.REQUEST);
        }
    }

    public void submitOwnerUnblockRequest(String ownerId, String reason) {
        if (hasPendingUnblockRequest(ownerId)) {
            return;
        }
        OwnerAccount owner = getOwnerAccount(ownerId);
        if (owner == null || !owner.isAccountBlocked()) {
            return;
        }
        UnblockRequest req = new UnblockRequest(owner.getOwnerId(), reason);
        req.setStudentName(owner.getDisplayName());
        req.setTargetRole("admin");
        req.setWardenId("admin@syncstay.com");
        unblockRequests.add(req);
        unblockJpa.save(req);
        notifyUser("admin@syncstay.com",
                "Unblock request from owner " + owner.getDisplayName(),
                AppNotification.Type.REQUEST);
    }

    public List<UnblockRequest> getPendingUnblockRequestsForOwner(String ownerEmail) {
        if (ownerEmail == null) {
            return List.of();
        }
        String key = ownerEmail.trim().toLowerCase();
        return unblockRequests.stream()
                .filter(u -> u.getStatus() == UnblockRequest.Status.PENDING)
                .filter(u -> "owner".equalsIgnoreCase(u.getTargetRole()))
                .filter(u -> key.equalsIgnoreCase(u.getWardenId()))
                .collect(Collectors.toList());
    }

    public List<UnblockRequest> getPendingOwnerUnblockRequestsForSuperAdmin() {
        return unblockRequests.stream()
                .filter(u -> u.getStatus() == UnblockRequest.Status.PENDING)
                .filter(u -> "admin".equalsIgnoreCase(u.getTargetRole()))
                .collect(Collectors.toList());
    }

    public boolean ownerCanHandleUnblockRequest(String ownerEmail, String requestId) {
        if (ownerEmail == null || requestId == null) {
            return false;
        }
        UnblockRequest req = unblockRequests.stream()
                .filter(u -> requestId.equals(u.getRequestId()))
                .findFirst()
                .orElse(null);
        if (req == null || req.getStatus() != UnblockRequest.Status.PENDING) {
            return false;
        }
        return "owner".equalsIgnoreCase(req.getTargetRole())
                && ownerEmail.equalsIgnoreCase(req.getWardenId());
    }

    public void approveWardenUnblockByOwner(String ownerEmail, String requestId) {
        if (!ownerCanHandleUnblockRequest(ownerEmail, requestId)) {
            return;
        }
        unblockRequests.stream().filter(u -> requestId.equals(u.getRequestId())).findFirst()
                .ifPresent(u -> {
                    u.setStatus(UnblockRequest.Status.APPROVED);
                    AdminAccount warden = findAdminByEmail(u.getStudentId());
                    if (warden != null) {
                        releaseWardenBlock(warden);
                    }
                    unblockJpa.save(u);
                    notifyUser(u.getStudentId(), "Your account has been unblocked.", AppNotification.Type.INFO);
                });
    }

    public void rejectWardenUnblockByOwner(String ownerEmail, String requestId) {
        if (!ownerCanHandleUnblockRequest(ownerEmail, requestId)) {
            return;
        }
        unblockRequests.stream().filter(u -> requestId.equals(u.getRequestId())).findFirst()
                .ifPresent(u -> {
                    u.setStatus(UnblockRequest.Status.REJECTED);
                    unblockJpa.save(u);
                    notifyUser(u.getStudentId(), "Your unblock request was rejected by the owner.",
                            AppNotification.Type.INFO);
                });
    }

    public void approveOwnerUnblockBySuperAdmin(String requestId) {
        unblockRequests.stream().filter(u -> requestId.equals(u.getRequestId())).findFirst()
                .ifPresent(u -> {
                    if (u.getStatus() != UnblockRequest.Status.PENDING
                            || !"admin".equalsIgnoreCase(u.getTargetRole())) {
                        return;
                    }
                    u.setStatus(UnblockRequest.Status.APPROVED);
                    OwnerAccount owner = getOwnerAccount(u.getStudentId());
                    if (owner != null) {
                        releaseOwnerBlock(owner);
                    }
                    unblockJpa.save(u);
                    notifyUser(u.getStudentId(), "Your account has been unblocked.", AppNotification.Type.INFO);
                });
    }

    public void rejectOwnerUnblockBySuperAdmin(String requestId) {
        unblockRequests.stream().filter(u -> requestId.equals(u.getRequestId())).findFirst()
                .ifPresent(u -> {
                    if (u.getStatus() != UnblockRequest.Status.PENDING
                            || !"admin".equalsIgnoreCase(u.getTargetRole())) {
                        return;
                    }
                    u.setStatus(UnblockRequest.Status.REJECTED);
                    unblockJpa.save(u);
                    notifyUser(u.getStudentId(), "Your unblock request was rejected by platform admin.",
                            AppNotification.Type.INFO);
                });
    }

    public boolean sendSkillRequest(String senderId, String receiverId, String skillName, SkillRequest.Mode mode) {
        Student sender = getStudent(senderId);
        Student receiver = getStudent(receiverId);
        if (sender == null || receiver == null || skillName == null || skillName.isBlank() || mode == null) {
            return false;
        }
        String sideA = HostelUtils.hostelSideForGender(sender.getGender());
        String sideB = HostelUtils.hostelSideForGender(receiver.getGender());
        if (!sideA.equalsIgnoreCase(sideB)) {
            return false;
        }
        persistStudents();
        String name = sender.getName() != null ? sender.getName() : sender.getStudentId();
        for (SkillRequest existing : SkillRequestManager.getSentRequests(senderId)) {
            if (existing.getReceiverId().equals(receiverId)
                    && existing.getSkillName().equalsIgnoreCase(skillName.trim())
                    && existing.getMode() == mode
                    && existing.getStatus() == SkillRequest.Status.PENDING) {
                return false;
            }
        }
        SkillRequestManager.sendRequest(senderId, receiverId, name, skillName.trim(), mode);
        persistSkillRequests();
        String action = mode == SkillRequest.Mode.TEACH ? "teach" : "learn";
        notifyUser(receiverId, name + " wants to " + action + " \"" + skillName.trim() + "\" with you.",
                AppNotification.Type.REQUEST);
        return true;
    }

    public boolean cancelSkillRequest(String requestId, String senderId) {
        for (SkillRequest r : getSentSkillRequests(senderId)) {
            if (requestId.equals(r.getRequestId()) && r.getStatus() == SkillRequest.Status.PENDING) {
                if (SkillRequestManager.cancelPendingRequest(r)) {
                    persistSkillRequests();
                    notifyUser(r.getReceiverId(), "A skill request was cancelled.", AppNotification.Type.INFO);
                    return true;
                }
            }
        }
        return false;
    }

    public List<SkillRequest> getIncomingSkillRequests(String studentId) {
        persistStudents();
        return SkillRequestManager.getIncomingRequests(studentId);
    }

    public List<SkillRequest> getSentSkillRequests(String studentId) {
        persistStudents();
        return SkillRequestManager.getSentRequests(studentId);
    }

    public void acceptSkillRequest(String requestId, String receiverId) {
        for (SkillRequest r : getIncomingSkillRequests(receiverId)) {
            if (requestId.equals(r.getRequestId()) && r.getStatus() == SkillRequest.Status.PENDING) {
                SkillRequestManager.acceptRequest(r);
                persistSkillRequests();
                notifyUser(r.getSenderId(), "Your skill request for \"" + r.getSkillName() + "\" was accepted.",
                        AppNotification.Type.INFO);
                return;
            }
        }
    }

    public void declineSkillRequest(String requestId, String receiverId) {
        for (SkillRequest r : getIncomingSkillRequests(receiverId)) {
            if (requestId.equals(r.getRequestId()) && r.getStatus() == SkillRequest.Status.PENDING) {
                SkillRequestManager.declineRequest(r);
                persistSkillRequests();
                notifyUser(r.getSenderId(), "Your skill request for \"" + r.getSkillName() + "\" was declined.",
                        AppNotification.Type.INFO);
                return;
            }
        }
    }

    public List<SkillRequest> getSkillRequestsFor(String studentId) {
        List<SkillRequest> all = new ArrayList<>();
        all.addAll(getIncomingSkillRequests(studentId));
        all.addAll(getSentSkillRequests(studentId));
        return all.stream().distinct().collect(Collectors.toList());
    }

    public List<Student> getSkillPeers(String studentId) {
        Student me = getStudent(studentId);
        if (me == null) return List.of();
        String side = HostelUtils.hostelSideForGender(me.getGender());
        List<Student> peers = students.stream()
                .filter(s -> !studentId.equals(s.getStudentId()))
                .filter(s -> side.equalsIgnoreCase(HostelUtils.hostelSideForGender(s.getGender())))
                .filter(s -> s.isProfileCompleted())
                .limit(20)
                .collect(Collectors.toList());
        peers.forEach(SkillProfileHelper::migrateLegacySkills);
        return peers;
    }

    public int countPendingInboxForStudent(String studentId) {
        return (int) getInboxForStudent(studentId, "incoming", "all").stream()
                .filter(InboxItem::isActionable)
                .count();
    }

    public List<InboxItem> getInboxForStudent(String studentId, String tab, String filter) {
        String normalizedTab = tab != null ? tab.toLowerCase() : "incoming";
        String normalizedFilter = filter != null ? filter.toLowerCase() : "all";
        List<InboxItem> items = new ArrayList<>();

        if (!"skill".equals(normalizedFilter)) {
            items.addAll(roommateInboxItems(studentId, normalizedTab));
        }
        if (!"roommate".equals(normalizedFilter)) {
            items.addAll(skillInboxItems(studentId, normalizedTab));
        }
        return items;
    }

    private List<InboxItem> roommateInboxItems(String studentId, String tab) {
        List<InboxItem> items = new ArrayList<>();
        for (RoommateRequest r : RequestManager.getAllRequests()) {
            boolean incoming = studentId.equals(r.getReceiverId());
            boolean sent = studentId.equals(r.getSenderId());
            if (!incoming && !sent) {
                continue;
            }
            boolean pending = r.getStatus() == RoommateRequest.Status.PENDING;
            if (!matchesInboxTab(tab, incoming, sent, pending)) {
                continue;
            }
            InboxItem item = new InboxItem();
            item.setRequestId(r.getRequestId());
            item.setKind(InboxItem.Kind.ROOMMATE);
            item.setDirection(incoming ? InboxItem.Direction.INCOMING : InboxItem.Direction.SENT);
            item.setOtherPartyId(incoming ? r.getSenderId() : r.getReceiverId());
            Student other = getStudent(item.getOtherPartyId());
            item.setOtherPartyName(other != null && other.getName() != null ? other.getName() : item.getOtherPartyId());
            item.setStatus(r.getStatus().name());
            item.setCompatibilityScore(r.getCompatibilityScore());
            item.setActionable(incoming && pending);
            items.add(item);
        }
        return items;
    }

    private List<InboxItem> skillInboxItems(String studentId, String tab) {
        List<InboxItem> items = new ArrayList<>();
        for (SkillRequest r : SkillRequestManager.getAllRequests()) {
            boolean incoming = studentId.equals(r.getReceiverId());
            boolean sent = studentId.equals(r.getSenderId());
            if (!incoming && !sent) {
                continue;
            }
            boolean pending = r.getStatus() == SkillRequest.Status.PENDING;
            if (!matchesInboxTab(tab, incoming, sent, pending)) {
                continue;
            }
            InboxItem item = new InboxItem();
            item.setRequestId(r.getRequestId());
            item.setKind(InboxItem.Kind.SKILL);
            item.setDirection(incoming ? InboxItem.Direction.INCOMING : InboxItem.Direction.SENT);
            item.setOtherPartyId(incoming ? r.getSenderId() : r.getReceiverId());
            item.setOtherPartyName(r.getSenderName() != null ? r.getSenderName() : item.getOtherPartyId());
            item.setStatus(r.getStatus().name());
            item.setSkillName(r.getSkillName());
            item.setSkillMode(r.getMode() != null ? r.getMode().name() : "");
            item.setActionable(incoming && pending);
            items.add(item);
        }
        return items;
    }

    private boolean matchesInboxTab(String tab, boolean incoming, boolean sent, boolean pending) {
        return switch (tab != null ? tab.toLowerCase() : "incoming") {
            case "sent" -> sent && pending;
            case "history" -> !pending;
            default -> incoming && pending;
        };
    }

    public List<AppNotification> getNotificationsFor(String userId, UserRole role) {
        return notifications.stream()
                .filter(n -> n.getTargetUserId() == null || "all".equals(n.getTargetUserId())
                        || userId.equals(n.getTargetUserId())
                        || (role == UserRole.WARDEN && n.getTargetUserId() != null && n.getTargetUserId().contains("admin"))
                        || (role == UserRole.ADMIN && n.getTargetUserId() != null && n.getTargetUserId().contains("admin"))
                        || role == UserRole.OWNER
                        || role == UserRole.SUPER_ADMIN)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsByHostelSide(String side) {
        return students.stream()
                .filter(s -> side.equalsIgnoreCase(HostelUtils.hostelSideForGender(s.getGender())))
                .collect(Collectors.toList());
    }

    public List<AdminAccount> getAdminsByHostelSide(String side) {
        return admins.stream()
                .filter(a -> side.equalsIgnoreCase(normalizeHostelType(a.getHostelSide())))
                .collect(Collectors.toList());
    }

    public List<Building> getBuildingsByHostelSide(String side) {
        return buildings.stream()
                .filter(b -> side.equalsIgnoreCase(normalizeHostelType(b.getHostelSide())))
                .collect(Collectors.toList());
    }

    private void notifyUser(String userId, String message, AppNotification.Type type) {
        AppNotification n = new AppNotification(message, type, userId);
        notifications.add(0, n);
        notificationJpa.save(n);
    }

    private void notifyAll(String message, AppNotification.Type type) {
        AppNotification n = new AppNotification(message, type, "all");
        notifications.add(0, n);
        notificationJpa.save(n);
    }

    public void persistAll() {
        persistOwners();
        persistStudents();
        persistRooms();
        persistBuildings();
        persistOwnerHostelRequests();
        persistJoinRequests();
        persistAdmins();
        persistRoommateRequests();
        persistSkillRequests();
        persistNotifications();
        persistUnblockRequests();
        persistPayments();
    }

    private void persistNotifications() {
        notificationJpa.saveAll(notifications);
    }

    private void persistUnblockRequests() {
        unblockJpa.saveAll(unblockRequests);
    }

    private void persistPayments() {
        paymentJpa.saveAll(payments);
    }

    private void persistAdmins() {
        admins.forEach(this::assignAdminIdIfMissing);
        adminJpa.saveAll(admins);
    }

    private void assignAdminIdIfMissing(AdminAccount admin) {
        if (admin == null || admin.getAdminId() != null) {
            return;
        }
        admin.setAdminId(nextAdminId());
    }

    private long nextAdminId() {
        long maxMem = admins.stream()
                .map(AdminAccount::getAdminId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        long maxDb = adminJpa.findAll().stream()
                .map(AdminAccount::getAdminId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        return Math.max(maxMem, maxDb) + 1;
    }

    private void persistOwners() {
        ownerJpa.saveAll(owners);
    }

    private void persistOwnerHostelRequests() {
        ownerHostelRequestJpa.saveAll(ownerHostelRequests);
    }

    private void persistStudents() {
        studentRepository.saveAll(students);
    }

    private void persistRooms() {
        roomRepository.saveAll(rooms);
    }

    private void persistBuildings() {
        buildingRepository.saveAll(buildings);
    }

    private void persistJoinRequests() {
        joinJpa.saveAll(joinRequests);
    }

    private void persistRoommateRequests() {
        roommateJpa.saveAll(RequestManager.getAllRequests());
    }

    private void persistSkillRequests() {
        skillJpa.deleteAll();
        skillJpa.saveAll(SkillRequestManager.getAllRequests());
    }

    private void persistRoomPreferenceRequests() {
        roomPreferenceJpa.saveAll(roomPreferenceRequests);
    }
}
