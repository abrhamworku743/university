package com.bahrdar_university.incident_reporting_system.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Role {
    USER("User"),
    OFFICER("Security Officer"),
    ADMIN("Administrator");

    private final String label;
}
