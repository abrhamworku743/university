package com.bahrdar_university.incident_reporting_system;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentCategory;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.repository.CategoryRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IEmailNotificationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EndToEndWorkflowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private IEmailNotificationService emailNotificationService;

    @Test
    void fullBitIncidentLifecycleEndToEnd() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String adminEmail = "e2e.admin." + suffix + "@bdu.edu.et";
        String studentEmail = "e2e.student." + suffix + "@gmail.com";
        String officerEmail = "e2e.officer." + suffix + "@bahrdar.edu.et";

        User admin = new User();
        admin.setFullName("E2E BiT Admin");
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode("AdminPass1"));
        admin.setRole(Role.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.saveAndFlush(admin);

        // 1. Public self-registration creates USER with Job (STUDENT/LECTURER/OTHER); OFFICER role is rejected
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"job":"STUDENT","email":"%s","password":"Student1"}
                                """, studentEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.job").value("STUDENT"));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"job":"OTHER","email":"officer.try@bdu.edu.et","password":"Password1","role":"OFFICER"}
                                """))
                .andExpect(status().isForbidden());

        // 2. Admin logs in using real form login
        MockHttpSession adminSession = login(adminEmail, "AdminPass1", "ADMIN");

        // 3. Normal Gmail account can be created by Admin too
        String gmailUserEmail = "normal.user." + suffix + "@gmail.com";
        MvcResult gmailUserRes = mockMvc.perform(post("/api/admin/users")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"fullName":"Normal Gmail User","email":"%s","password":"Password1","role":"USER"}
                                """, gmailUserEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(gmailUserEmail))
                .andReturn();
        String gmailUserId = objectMapper.readTree(gmailUserRes.getResponse().getContentAsString()).get("id").asText();

        // 3b. Admin sends password reset email and user resets password with code
        org.mockito.Mockito.when(emailNotificationService.sendPasswordResetEmail(
                        org.mockito.ArgumentMatchers.eq(gmailUserEmail),
                        org.mockito.ArgumentMatchers.eq("Normal Gmail User"),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyInt(),
                        org.mockito.ArgumentMatchers.eq(true)))
                .thenReturn(true);

        mockMvc.perform(post("/api/admin/users/" + gmailUserId + "/password-reset-email")
                        .session(adminSession)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(gmailUserEmail))
                .andExpect(jsonPath("$.emailSent").value(true));

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(emailNotificationService).sendPasswordResetEmail(
                org.mockito.ArgumentMatchers.eq(gmailUserEmail),
                org.mockito.ArgumentMatchers.eq("Normal Gmail User"),
                codeCaptor.capture(),
                org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.eq(true));

        mockMvc.perform(post("/api/auth/reset-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"email":"%s","code":"%s","newPassword":"ResetPass1","confirmPassword":"ResetPass1"}
                                """, gmailUserEmail, codeCaptor.getValue())))
                .andExpect(status().isOk());

        login(gmailUserEmail, "ResetPass1", "USER");

        // 4. Admin creates BiT Officer
        MvcResult officerRes = mockMvc.perform(post("/api/admin/users")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"fullName":"BiT Officer","email":"%s","password":"Officer1","role":"OFFICER"}
                                """, officerEmail)))
                .andExpect(status().isCreated())
                .andReturn();
        String officerId = objectMapper.readTree(officerRes.getResponse().getContentAsString()).get("id").asText();

        // 5. Self-registered User logs in and submits incident with optional Google Maps coordinates
        MockHttpSession studentSession = login(studentEmail, "Student1", "USER");
        IncidentCategory cat = categoryRepository.findByActiveTrueOrderByNameAsc().getFirst();
        String dt = LocalDateTime.now().minusMinutes(30).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        MvcResult createRes = mockMvc.perform(multipart("/api/incidents")
                        .session(studentSession)
                        .with(csrf())
                        .param("categoryId", String.valueOf(cat.getId()))
                        .param("location", "BiT Main Library - Floor 2")
                        .param("latitude", "11.5975")
                        .param("longitude", "37.3955")
                        .param("incidentDatetime", dt)
                        .param("description", "Broken glass door near the study hall entrance."))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.latitude").value(11.5975))
                .andExpect(jsonPath("$.longitude").value(37.3955))
                .andReturn();
        String incidentId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asText();

        // 6. Admin reviews, prioritizes, and assigns officer
        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\",\"note\":\"Reviewing report\",\"visibleToReporter\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(put("/api/incidents/" + incidentId + "/priority")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"HIGH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"));

        mockMvc.perform(post("/api/incidents/" + incidentId + "/assign")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"officerId\":\"%s\",\"note\":\"Please inspect now\"}", officerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        // 7. Officer logs in, starts work, and resolves incident
        MockHttpSession officerSession = login(officerEmail, "Officer1", "OFFICER");

        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(officerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"note\":\"On site\",\"visibleToReporter\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(officerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"note\":\"Door secured and maintenance notified\",\"visibleToReporter\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // 8. Admin closes incident and verifies Student sees final CLOSED state & GPS pin
        mockMvc.perform(post("/api/incidents/" + incidentId + "/status")
                        .session(adminSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\",\"note\":\"Verified closed\",\"visibleToReporter\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        MvcResult studentView = mockMvc.perform(get("/api/incidents/" + incidentId)
                        .session(studentSession))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode finalJson = objectMapper.readTree(studentView.getResponse().getContentAsString());
        assertThat(finalJson.get("status").asText()).isEqualTo("CLOSED");
        assertThat(finalJson.get("latitude").asDouble()).isEqualTo(11.5975);
        assertThat(finalJson.get("longitude").asDouble()).isEqualTo(37.3955);

        mockMvc.perform(get("/api/notifications")
                        .session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").isNumber());
    }

    private MockHttpSession login(String email, String password, String expectedRole) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", email)
                        .param("password", password))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.role").value(expectedRole))
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        return session;
    }
}
