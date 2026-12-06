package com.bahrdar_university.incident_reporting_system.business.config;

import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos;
import com.bahrdar_university.incident_reporting_system.business.entity.CampusLocation;
import com.bahrdar_university.incident_reporting_system.business.entity.EmergencyContact;
import com.bahrdar_university.incident_reporting_system.business.entity.IncidentCategory;
import com.bahrdar_university.incident_reporting_system.business.entity.SlaPolicy;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Job;
import com.bahrdar_university.incident_reporting_system.business.enums.Priority;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.repository.CampusLocationRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.CategoryRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.EmergencyContactRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.SlaPolicyRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
@Component// Spring Boot ውስጥ አንድን Java class Spring Bean እንዲሆን
@Order(1)
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    static final List<String[]> DEFAULT_CATEGORIES = List.of(
            new String[]{"Theft or suspected loss of property", "Stolen or missing personal or university property"},
            new String[]{"Lost and found property", "Items lost on campus or found and handed in"},
            new String[]{"Facility damage or maintenance concern", "Broken, damaged or unsafe facilities and equipment"},
            new String[]{"Fire or smoke concern", "Fire, smoke, burning smell or fire-safety equipment problems"},
            new String[]{"Medical or personal safety concern", "Injuries, health emergencies or personal safety worries"},
            new String[]{"Suspicious or unsafe condition", "Suspicious people, activity or hazardous conditions"},
            new String[]{"Other campus safety concern", "Anything else that affects campus safety"});

    private final CategoryRepository categories;
    private final UserRepository users;
    private final CampusLocationRepository campusLocations;
    private final EmergencyContactRepository emergencyContacts;
    private final SlaPolicyRepository slaPolicies;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminName;
    private final String adminPassword;

    public DataInitializer(CategoryRepository categories, UserRepository users, PasswordEncoder encoder,
                           @Value("${ucsirs.bootstrap.admin.email:}") String adminEmail,
                           @Value("${ucsirs.bootstrap.admin.full-name:System Administrator}") String adminName,
                           @Value("${ucsirs.bootstrap.admin.password:}") String adminPassword) {
        this(categories, users, null, null, null, encoder, adminEmail, adminName, adminPassword);
    }

    @Autowired
    public DataInitializer(CategoryRepository categories, UserRepository users,
                           CampusLocationRepository campusLocations,
                           EmergencyContactRepository emergencyContacts,
                           SlaPolicyRepository slaPolicies,
                           PasswordEncoder encoder,
                           @Value("${ucsirs.bootstrap.admin.email:}") String adminEmail,
                           @Value("${ucsirs.bootstrap.admin.full-name:System Administrator}") String adminName,
                           @Value("${ucsirs.bootstrap.admin.password:}") String adminPassword) {
        this.categories = categories;
        this.users = users;
        this.campusLocations = campusLocations;
        this.emergencyContacts = emergencyContacts;
        this.slaPolicies = slaPolicies;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminName = adminName;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedCategories();
        seedCampusLocations();
        seedEmergencyContacts();
        seedSlaPolicies();
        bootstrapAdmin();
    }

    private void seedCategories() {
        if (categories.count() > 0) {
            return;
        }
        for (String[] def : DEFAULT_CATEGORIES) {
            IncidentCategory c = new IncidentCategory();
            c.setName(def[0]);
            c.setDescription(def[1]);
            c.setActive(true);
            categories.save(c);
        }
        log.info("Seeded {} default incident categories.", DEFAULT_CATEGORIES.size());
    }

    private void bootstrapAdmin() {
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("No administrator exists. Set ucsirs.bootstrap.admin.email and "
                    + "ucsirs.bootstrap.admin.password (or the UCSIRS_ADMIN_EMAIL / UCSIRS_ADMIN_PASSWORD "
                    + "environment variables) and restart to create the first administrator.");
            return;
        }
        if (!adminPassword.matches(UserDtos.PASSWORD_RULE)) {
            log.error("Bootstrap administrator NOT created: {}", UserDtos.PASSWORD_MESSAGE);
            return;
        }
        User admin = new User();
        admin.setFullName(adminName.trim());
        admin.setEmail(adminEmail.trim().toLowerCase(Locale.ROOT));
        admin.setPasswordHash(encoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        admin.setJob(Job.OTHER);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        users.save(admin);
        log.info("Created the first administrator account: {}", admin.getEmail());
    }

    private void seedCampusLocations() {
        if (campusLocations == null || campusLocations.count() > 0) {
            return;
        }
        List<Object[]> defaults = List.of(
                new Object[]{"BIT-LIB", "BiT Main Library (Engineering Library)", "Library Zone", 11.5975, 37.3955},
                new Object[]{"BIT-GATE", "BiT Main Gate & Guard Post", "Perimeter Security", 11.5960, 37.3942},
                new Object[]{"BIT-ACAD", "Academic & Lecture Blocks", "Central Campus", 11.5980, 37.3962},
                new Object[]{"BIT-LABS", "Engineering Labs & Workshops", "Engineering Complex", 11.5985, 37.3970},
                new Object[]{"BIT-ICT", "ICT & Computer Center", "Technology Block", 11.5978, 37.3958},
                new Object[]{"BIT-DORM", "Student Dormitories", "Residential Zone", 11.5992, 37.3948},
                new Object[]{"BIT-CAFE", "Student Cafeteria & Lounge", "Student Services", 11.5988, 37.3952},
                new Object[]{"BIT-ADMIN", "Administration & Registrar Building", "Administration Zone", 11.5970, 37.3950},
                new Object[]{"BIT-SPORT", "Sports Field & Campus Grounds", "Athletics & Grounds", 11.5998, 37.3965}
        );
        for (Object[] row : defaults) {
            CampusLocation loc = new CampusLocation();
            loc.setCode((String) row[0]);
            loc.setName((String) row[1]);
            loc.setBuildingOrZone((String) row[2]);
            loc.setLatitude((Double) row[3]);
            loc.setLongitude((Double) row[4]);
            loc.setActive(true);
            campusLocations.save(loc);
        }
        log.info("Seeded {} default BiT campus locations.", defaults.size());
    }

    private void seedEmergencyContacts() {
        if (emergencyContacts == null || emergencyContacts.count() > 0) {
            return;
        }
        saveContact("BiT Campus Security Control Desk", "Campus Security", "+251-58-220-0001", "24/7", 1);
        saveContact("BiT Student Clinic & First Aid", "Health Services", "+251-58-220-0002", "24/7", 2);
        saveContact("Campus Fire & Safety Response", "Safety & Fire Unit", "+251-58-220-0003", "24/7", 3);
        saveContact("Office of Student Affairs", "Student Services", "+251-58-220-0004", "Mon-Fri 08:00-17:00", 4);
        log.info("Seeded default BiT emergency contacts.");
    }

    private void saveContact(String name, String department, String phone, String hours, int order) {
        EmergencyContact c = new EmergencyContact();
        c.setName(name);
        c.setDepartment(department);
        c.setPhone(phone);
        c.setAvailableHours(hours);
        c.setPriorityOrder(order);
        c.setActive(true);
        emergencyContacts.save(c);
    }

    private void seedSlaPolicies() {
        if (slaPolicies == null || slaPolicies.count() > 0) {
            return;
        }
        saveSla("Default Critical SLA", Priority.CRITICAL, 15, 240, 120);
        saveSla("Default High SLA", Priority.HIGH, 30, 720, 360);
        saveSla("Default Medium SLA", Priority.MEDIUM, 120, 2880, 1440);
        saveSla("Default Low SLA", Priority.LOW, 240, 7200, 4320);
        log.info("Seeded 4 default SLA policies.");
    }

    private void saveSla(String name, Priority priority, int responseMin, int resolutionMin, int escalationMin) {
        SlaPolicy p = new SlaPolicy();
        p.setName(name);
        p.setPriority(priority);
        p.setResponseTargetMinutes(responseMin);
        p.setResolutionTargetMinutes(resolutionMin);
        p.setEscalationMinutes(escalationMin);
        p.setActive(true);
        slaPolicies.save(p);
    }
}
