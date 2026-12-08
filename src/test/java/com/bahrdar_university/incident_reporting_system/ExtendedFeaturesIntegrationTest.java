package com.bahrdar_university.incident_reporting_system;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentCategory;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Job;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.repository.CategoryRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.IncidentRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.NotificationRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.ISlaPolicyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExtendedFeaturesIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private IncidentRepository incidentRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private ISlaPolicyService slaPolicyService;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @PersistenceContext private EntityManager em;

    @Test
    void extendedIncidentAndResponderWorkflowsWorkEndToEnd() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        User admin = saveUser("Ext Admin", "ext.admin." + suffix + "@bdu.edu.et", Role.ADMIN, "AdminPass1");
        User officer = saveUser("Ext Officer", "ext.officer." + suffix + "@bdu.edu.et", Role.OFFICER, "Officer1");
        User student = saveUser("Ext User", "ext.student." + suffix + "@bdu.edu.et", Role.USER, "Student1");

        MockHttpSession adminSession = login(admin.getEmail(), "AdminPass1");
        MockHttpSession officerSession = login(officer.getEmail(), "Officer1");
        MockHttpSession studentSession = login(student.getEmail(), "Student1");

        // 1. Seeded campus locations, emergency contacts, and nearest GPS lookup
        mockMvc.perform(get("/api/campus-locations").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").isNumber());

        mockMvc.perform(get("/api/campus-locations/nearest")
                        .session(studentSession)
                        .param("latitude", "11.5975")
                        .param("longitude", "37.3955"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("BIT-LIB"));

        mockMvc.perform(get("/api/emergency-contacts").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].phone").isNotEmpty());

        // 2. Admin publishes safety announcement targeted to USER role
        mockMvc.perform(post("/api/admin/announcements")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Library Night Escort","message":"Security escort available from 9 PM.","severity":"INFO","targetRole":"USER"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/announcements").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title=='Library Night Escort')]").exists());

        // 3. Officer registers device and Admin schedules shift
        mockMvc.perform(post("/api/devices")
                        .session(officerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"deviceName":"Patrol Phone","platform":"ANDROID","deviceToken":"token-%s"}
                                """, suffix)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));

        String shiftStart = LocalDateTime.now().plusHours(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String shiftEnd = LocalDateTime.now().plusHours(9).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        MvcResult shiftRes = mockMvc.perform(post("/api/admin/shifts")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"officerId":"%s","shiftStart":"%s","shiftEnd":"%s","notes":"Night patrol"}
                                """, officer.getPublicId(), shiftStart, shiftEnd)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andReturn();
        String shiftId = objectMapper.readTree(shiftRes.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(patch("/api/shifts/" + shiftId + "/status")
                        .session(officerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // 4. Create incident and exercise comments, witnesses, evidence, escalation, SLA, feedback, audit logs
        IncidentCategory cat = categoryRepository.findByActiveTrueOrderByNameAsc().getFirst();
        String incRes = mockMvc.perform(multipart("/api/incidents")
                        .session(studentSession)
                        .with(csrf())
                        .param("categoryId", String.valueOf(cat.getId()))
                        .param("location", "BiT Main Library")
                        .param("incidentDatetime", LocalDateTime.now().minusMinutes(10).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .param("description", "Suspicious activity near study room B."))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String incidentId = objectMapper.readTree(incRes).get("id").asText();

        // Review & assign
        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(adminSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/incidents/" + incidentId + "/assign")
                        .session(adminSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"officerId\":\"%s\"}", officer.getPublicId())))
                .andExpect(status().isOk());

        // Student adds public comment & witness; officer adds internal comment & evidence
        mockMvc.perform(post("/api/incidents/" + incidentId + "/comments")
                        .session(studentSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"I am near the front desk now.\",\"internalOnly\":false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/incidents/" + incidentId + "/comments")
                        .session(officerSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"Checking CCTV camera #4.\",\"internalOnly\":true}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/incidents/" + incidentId + "/comments").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(post("/api/incidents/" + incidentId + "/witnesses")
                        .session(studentSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Dawit Tadesse\",\"affiliation\":\"Student\"}"))
                .andExpect(status().isCreated());

        String evJson = mockMvc.perform(post("/api/incidents/" + incidentId + "/evidence")
                        .session(officerSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"CCTV Clip 14\",\"evidenceType\":\"CCTV\",\"note\":\"Recorded entrance clip\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String evidenceId = objectMapper.readTree(evJson).get("id").asText();

        mockMvc.perform(post("/api/incidents/" + incidentId + "/evidence/" + evidenceId + "/verify")
                        .session(adminSession).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verified").value(true));

        // Officer escalates to CRITICAL, admin acknowledges and checks SLA
        String escJson = mockMvc.perform(post("/api/incidents/" + incidentId + "/escalations")
                        .session(officerSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPriority\":\"CRITICAL\",\"reason\":\"Potential active threat\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.newPriority").value("CRITICAL"))
                .andReturn().getResponse().getContentAsString();
        String escId = objectMapper.readTree(escJson).get("id").asText();

        mockMvc.perform(post("/api/incidents/" + incidentId + "/escalations/" + escId + "/acknowledge")
                        .session(adminSession).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acknowledged").value(true));

        mockMvc.perform(get("/api/incidents/" + incidentId + "/sla").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyName").value("Default Critical SLA"));

        // Feedback blocked before RESOLVED, allowed after RESOLVED
        mockMvc.perform(post("/api/incidents/" + incidentId + "/feedback")
                        .session(studentSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Great\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(officerSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(officerSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"note\":\"Area cleared\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/incidents/" + incidentId + "/feedback")
                        .session(studentSession).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"responseSpeedRating\":5,\"comment\":\"Very quick response\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        // Audit logs visible to ADMIN, forbidden for STUDENT
        mockMvc.perform(get("/api/admin/audit-logs")
                        .session(adminSession)
                        .param("entityId", incidentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/admin/audit-logs").session(studentSession))
                .andExpect(status().isForbidden());

        // Notifications: student can delete own notification, cannot delete admin's, and can delete all own
        String studentNotifs = mockMvc.perform(get("/api/notifications").session(studentSession))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String studentNotifId = objectMapper.readTree(studentNotifs).get("items").get(0).get("id").asText();

        // Officer cannot delete student's notification -> 404
        mockMvc.perform(delete("/api/notifications/" + studentNotifId)
                        .session(officerSession).with(csrf()))
                .andExpect(status().isNotFound());

        // Student deletes one notification -> 204, then deletes remaining -> 204
        mockMvc.perform(delete("/api/notifications/" + studentNotifId)
                        .session(studentSession).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/notifications")
                        .session(studentSession).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/notifications/unread-count").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unread").value(0));

        // Incident delete: non-admin forbidden, unexported incident rejected with 409, exported incident deletes cleanly
        mockMvc.perform(delete("/api/admin/incidents/" + incidentId)
                        .session(studentSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/admin/incidents/" + incidentId)
                        .session(adminSession).with(csrf()))
                .andExpect(status().isConflict());

        // Export to Excel CSV stamps exportedAt
        mockMvc.perform(get("/api/admin/incidents/export")
                        .session(adminSession)
                        .param("q", "BiT Main Library"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/incidents/" + incidentId).session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exportedAt").isNotEmpty())
                .andExpect(jsonPath("$.actions.canDelete").value(true));

        // Admin deletes exported incident (including comments, witnesses, evidence, escalations, feedback, updates)
        mockMvc.perform(delete("/api/admin/incidents/" + incidentId)
                        .session(adminSession).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/incidents/" + incidentId).session(adminSession))
                .andExpect(status().isNotFound());

        // Scheduled SLA breach monitor notifies admins + assigned officer once without duplicates
        String oldIncJson = mockMvc.perform(multipart("/api/incidents")
                        .session(studentSession)
                        .with(csrf())
                        .param("categoryId", String.valueOf(cat.getId()))
                        .param("location", "BiT Gate")
                        .param("incidentDatetime", LocalDateTime.now().minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .param("description", "Gate barrier damaged and left unattended."))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        UUID slaIncidentPublicId = UUID.fromString(objectMapper.readTree(oldIncJson).get("id").asText());

        em.flush();
        em.createQuery("update Incident i set i.createdAt = :old where i.publicId = :pid")
                .setParameter("old", LocalDateTime.now().minusDays(4))
                .setParameter("pid", slaIncidentPublicId)
                .executeUpdate();
        em.clear();

        long adminUnreadBefore = notificationRepository.countByUserIdAndReadFlagFalse(admin.getId());
        int firstRunNotified = slaPolicyService.checkAndNotifyBreaches();
        assertThat(firstRunNotified).isGreaterThanOrEqualTo(1);
        assertThat(notificationRepository.countByUserIdAndReadFlagFalse(admin.getId()))
                .isGreaterThan(adminUnreadBefore);

        // Second run on same unchanged incident must not emit duplicate notifications
        int secondRunNotified = slaPolicyService.checkAndNotifyBreaches();
        assertThat(secondRunNotified).isZero();
    }

    private User saveUser(String name, String email, Role role, String rawPassword) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setJob(role == Role.USER ? Job.STUDENT : Job.OTHER);
        u.setAccountStatus(AccountStatus.ACTIVE);
        return userRepository.saveAndFlush(u);
    }

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", email)
                        .param("password", password))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) res.getRequest().getSession(false);
        assertThat(session).isNotNull();
        return session;
    }
}
