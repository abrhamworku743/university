package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.ResponderOpsDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface ISlaPolicyService {
    List<SlaPolicyDto> listAll();
    SlaPolicyDto create(UserPrincipal principal, SlaPolicyRequest request);
    SlaPolicyDto update(UserPrincipal principal, UUID id, SlaPolicyRequest request);
    void delete(UserPrincipal principal, UUID id);
    IncidentSlaStatusDto evaluateIncident(UserPrincipal principal, UUID incidentId);
    List<IncidentSlaStatusDto> findBreachedIncidents();
    int checkAndNotifyBreaches();
}
