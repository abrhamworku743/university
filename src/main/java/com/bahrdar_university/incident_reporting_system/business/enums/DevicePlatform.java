package com.bahrdar_university.incident_reporting_system.business.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DevicePlatform {
    ANDROID("Android"),
    IOS("iOS"),
    WEB("Web"),
    RADIO("Patrol Radio");

    private final String label;
}
