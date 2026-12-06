package com.bahrdar_university.incident_reporting_system.business.dto;

import com.bahrdar_university.incident_reporting_system.business.entity.AuditLog;

import java.time.LocalDateTime;
import java.util.UUID;

public final class AuditLogDtos {

    private AuditLogDtos() {
    }

    public record AuditLogDto(
            UUID id,
            String actorEmail,
            String actorRole,
            String action,
            String entityType,
            String entityId,
            String details,
            String ipAddress,
            LocalDateTime createdAt) {

        public static AuditLogDto from(AuditLog log) {
            return new AuditLogDto(
                    log.getPublicId(),
                    log.getActorEmail(),
                    log.getActorRole(),
                    log.getAction(),
                    log.getEntityType(),
                    log.getEntityId(),
                    log.getDetails(),
                    log.getIpAddress(),
                    log.getCreatedAt());
        }
    }
}
