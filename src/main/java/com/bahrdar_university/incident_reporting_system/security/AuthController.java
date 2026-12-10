package com.bahrdar_university.incident_reporting_system.security;

import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.ForgotPasswordRequest;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.PasswordResetResponse;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.RegisterRequest;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.ResetPasswordWithCodeRequest;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.UserDto;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IUserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final IUserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<PasswordResetResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(userService.requestPasswordReset(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<PasswordResetResponse> resetPassword(@Valid @RequestBody ResetPasswordWithCodeRequest request) {
        return ResponseEntity.ok(userService.confirmPasswordReset(request));
    }

    /** Lets the browser obtain the XSRF-TOKEN cookie before its first state-changing request. */
    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf() {
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.me(principal);
    }
}
