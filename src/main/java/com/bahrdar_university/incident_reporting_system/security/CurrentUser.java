package com.bahrdar_university.incident_reporting_system.security;

import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
@AllArgsConstructor
@Component
public class CurrentUser {

    private final UserRepository users;

    public User load(UserPrincipal principal) {
        return users.findById(principal.getId())
                .orElseThrow(() -> ApiException.notFound("Authenticated user not found."));
    }
}
