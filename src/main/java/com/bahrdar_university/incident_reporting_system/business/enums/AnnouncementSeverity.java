package com.bahrdar_university.incident_reporting_system.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AnnouncementSeverity {
    INFO("Info"),
    WARNING("Warning"),
    URGENT("Urgent");

    private final String label;
}
