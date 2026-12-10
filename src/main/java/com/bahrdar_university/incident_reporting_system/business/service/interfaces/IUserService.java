package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.PageResponse;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.*;
import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface IUserService {
    UserDto register(RegisterRequest r);
    UserDto adminCreate(CreateUserRequest r);
    PageResponse<UserDto> search(String q, Role role, AccountStatus status, int page, int size);
    UserDto get(UUID id);
    UserDto adminUpdate(UserPrincipal actor, UUID id, UpdateUserRequest r);
    UserDto setStatus(UserPrincipal actor, UUID id, AccountStatus status);
    void resetPassword(UUID id, String newPassword);
    List<OfficerDto> activeOfficers();
    UserDto me(UserPrincipal principal);
    UserDto updateProfile(UserPrincipal principal, ProfileUpdateRequest r);
    void changePassword(UserPrincipal principal, ChangePasswordRequest r);
    PasswordResetResponse requestPasswordReset(ForgotPasswordRequest r);
    PasswordResetResponse confirmPasswordReset(ResetPasswordWithCodeRequest r);
    AdminSendPasswordResetResponse adminSendPasswordResetEmail(UserPrincipal actor, UUID id);
}
