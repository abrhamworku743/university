package com.bahrdar_university.incident_reporting_system.business.controller;

import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.ChangePasswordRequest;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.ProfileUpdateRequest;
import com.bahrdar_university.incident_reporting_system.business.dto.UserDtos.UserDto;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IUserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@AllArgsConstructor
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final IUserService userService;
    @GetMapping
    public UserDto get(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.me(principal);
    }

    @PutMapping
    public UserDto update(@AuthenticationPrincipal UserPrincipal principal,
                          @Valid @RequestBody ProfileUpdateRequest request) {
        return userService.updateProfile(principal, request);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal UserPrincipal principal,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(principal, request);
        return ResponseEntity.noContent().build();
    }
}
