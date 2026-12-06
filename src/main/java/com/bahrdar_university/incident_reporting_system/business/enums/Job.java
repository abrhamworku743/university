package com.bahrdar_university.incident_reporting_system.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Job {
    STUDENT("Student"),
    LECTURER("Lecturer"),
    OTHER("Other");

    private final String label;
}
