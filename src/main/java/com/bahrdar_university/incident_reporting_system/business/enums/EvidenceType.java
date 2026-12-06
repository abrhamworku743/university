package com.bahrdar_university.incident_reporting_system.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EvidenceType {
    CCTV("CCTV Footage"),
    PHYSICAL_ITEM("Physical Item"),
    DOCUMENT("Document"),
    DIGITAL_LOG("Digital Log"),
    OTHER("Other");

    private final String label;
}
