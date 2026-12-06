package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.*;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Job;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.repository.IncidentRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import com.bahrdar_university.incident_reporting_system.security.CurrentUser;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository users;
    @Mock
    private IncidentRepository incidents;
    @Mock
    private PasswordEncoder encoder;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(users, incidents, encoder, new CurrentUser(users));
    }

    private static User user(Long id, Role role, AccountStatus status, long sessionVersion) {
        User u = new User();
        u.setId(id);
        u.setFullName("Test User");
        u.setEmail("user" + id + "@bahrdar.edu.et");
        u.setPasswordHash("encoded");
        u.setRole(role);
        u.setAccountStatus(status);
        u.setSessionVersion(sessionVersion);
        return u;
    }

    @Test
    void registerNormalizesEmailAndCreatesUserWithJob() {
        when(users.existsByEmailIgnoreCase("student@bahrdar.edu.et")).thenReturn(false);
        when(encoder.encode("Pass@123")).thenReturn("hash");
        when(users.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDto dto = service.register(new RegisterRequest(
                "  Abebe Kebede ", " STUDENT@BAHRDAR.EDU.ET ", "Pass@123", "Pass@123", Job.STUDENT, " +251911000000 "));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.email()).isEqualTo("student@bahrdar.edu.et");
        assertThat(dto.role()).isEqualTo(Role.USER);
        assertThat(dto.job()).isEqualTo(Job.STUDENT);
        assertThat(dto.phone()).isEqualTo("+251911000000");

        // Self-registration with job + email + password only derives name and rejects OFFICER role
        when(users.existsByEmailIgnoreCase("lecturer@bdu.edu.et")).thenReturn(false);
        UserDto minimalDto = service.register(new RegisterRequest(
                null, "lecturer@bdu.edu.et", "Pass@123", null, Job.LECTURER, null, null));
        assertThat(minimalDto.role()).isEqualTo(Role.USER);
        assertThat(minimalDto.job()).isEqualTo(Job.LECTURER);
        assertThat(minimalDto.fullName()).isEqualTo("lecturer");

        assertThatThrownBy(() -> service.register(new RegisterRequest(
                "Officer Try", "officer.try@bdu.edu.et", "Pass@123", "Pass@123", Job.OTHER, Role.OFFICER, null)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("USER role");
    }

    @Test
    void registerRejectsMismatchNonBitDomainAndDuplicateEmail() {
        assertThatThrownBy(() -> service.register(new RegisterRequest(
                "Abebe", "abebe@bdu.edu.et", "Pass@123", "Other@123", Job.STUDENT, null)))
                .isInstanceOf(ApiException.class)
                .hasMessage("Passwords do not match.");

        assertThatThrownBy(() -> service.adminCreate(new CreateUserRequest(
                "Outsider", "outsider@gmail.com", "Pass@123", Role.USER, null)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("@bdu.edu.et");

        when(users.existsByEmailIgnoreCase("dup@bdu.edu.et")).thenReturn(true);
        assertThatThrownBy(() -> service.register(new RegisterRequest(
                "Abebe", "dup@bdu.edu.et", "Pass@123", "Pass@123", Job.OTHER, null)))
                .isInstanceOf(ApiException.class)
                .hasMessage("An account with this email already exists.");
    }

    @Test
    void resetAndChangePasswordBumpSessionVersion() {
        User target = user(5L, Role.OFFICER, AccountStatus.ACTIVE, 0L);
        when(users.findByPublicId(target.getPublicId())).thenReturn(Optional.of(target));
        when(users.findById(5L)).thenReturn(Optional.of(target));
        when(encoder.encode("NewPass@123")).thenReturn("newHash");

        service.resetPassword(target.getPublicId(), "NewPass@123");
        assertThat(target.effectiveSessionVersion()).isEqualTo(1L);
        assertThat(target.getPasswordHash()).isEqualTo("newHash");

        UserPrincipal principal = new UserPrincipal(target);
        when(encoder.matches("NewPass@123", "newHash")).thenReturn(true);
        when(encoder.matches("BrandNew@123", "newHash")).thenReturn(false);
        when(encoder.encode("BrandNew@123")).thenReturn("brandNewHash");

        service.changePassword(principal, new ChangePasswordRequest("NewPass@123", "BrandNew@123", "BrandNew@123"));
        assertThat(target.effectiveSessionVersion()).isEqualTo(2L);
        assertThat(target.getPasswordHash()).isEqualTo("brandNewHash");
        verify(users, org.mockito.Mockito.times(2)).save(target);
    }

    @Test
    void adminCannotDeactivateSelfOrLastActiveAdmin() {
        User admin = user(1L, Role.ADMIN, AccountStatus.ACTIVE, 0L);
        UserPrincipal actor = new UserPrincipal(admin);
        when(users.findByPublicId(admin.getPublicId())).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.setStatus(actor, admin.getPublicId(), AccountStatus.INACTIVE))
                .isInstanceOf(ApiException.class)
                .hasMessage("You cannot deactivate your own account.");

        User otherAdmin = user(2L, Role.ADMIN, AccountStatus.ACTIVE, 0L);
        when(users.findByPublicId(otherAdmin.getPublicId())).thenReturn(Optional.of(otherAdmin));
        when(users.countByRoleAndAccountStatus(Role.ADMIN, AccountStatus.ACTIVE)).thenReturn(1L);

        assertThatThrownBy(() -> service.setStatus(actor, otherAdmin.getPublicId(), AccountStatus.INACTIVE))
                .isInstanceOf(ApiException.class)
                .hasMessage("At least one active administrator is required.");
    }
}
