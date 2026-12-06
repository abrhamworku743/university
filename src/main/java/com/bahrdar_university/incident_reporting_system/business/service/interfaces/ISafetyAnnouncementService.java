package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.ResponderOpsDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface ISafetyAnnouncementService {
    List<AnnouncementDto> visibleFor(UserPrincipal principal);
    List<AnnouncementDto> listAll();
    AnnouncementDto create(UserPrincipal principal, AnnouncementRequest request);
    AnnouncementDto update(UserPrincipal principal, UUID id, AnnouncementRequest request);
    void delete(UserPrincipal principal, UUID id);
}
