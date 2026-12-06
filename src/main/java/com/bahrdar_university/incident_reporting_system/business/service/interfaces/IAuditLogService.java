package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.AuditLogDtos.AuditLogDto;
import com.bahrdar_university.incident_reporting_system.business.dto.PageResponse;
import com.bahrdar_university.incident_reporting_system.business.entity.User;

public interface IAuditLogService {
    void record(User actor, String action, String entityType, String entityId, String details);
    void record(User actor, String action, String entityType, String entityId, String details, String ipAddress);
    PageResponse<AuditLogDto> search(String action, String entityType, String entityId, int page, int size);
}
