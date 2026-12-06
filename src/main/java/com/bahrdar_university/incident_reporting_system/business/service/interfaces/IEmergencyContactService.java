package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.EmergencyContactDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface IEmergencyContactService {
    List<EmergencyContactDto> list(boolean includeInactive);
    EmergencyContactDto create(UserPrincipal principal, EmergencyContactRequest request);
    EmergencyContactDto update(UserPrincipal principal, UUID id, EmergencyContactRequest request);
    void delete(UserPrincipal principal, UUID id);
}
