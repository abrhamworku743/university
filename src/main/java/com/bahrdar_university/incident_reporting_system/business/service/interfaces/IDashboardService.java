package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.DashboardDtos.Dashboard;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

public interface IDashboardService {
    Dashboard build(UserPrincipal principal);
}
