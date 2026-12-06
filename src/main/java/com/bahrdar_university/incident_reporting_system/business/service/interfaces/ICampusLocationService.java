package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.CampusLocationDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface ICampusLocationService {
    List<CampusLocationDto> list(boolean includeInactive);
    CampusLocationDto create(UserPrincipal principal, CampusLocationRequest request);
    CampusLocationDto update(UserPrincipal principal, UUID id, CampusLocationRequest request);
    void delete(UserPrincipal principal, UUID id);
    NearestLocationDto findNearest(double latitude, double longitude);
}
