package com.bahrdar_university.incident_reporting_system.business.dto;

import com.bahrdar_university.incident_reporting_system.business.entity.Notification;

import java.time.LocalDateTime;
import java.util.UUID;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationDto(UUID id, String message, boolean read, LocalDateTime createdAt, UUID incidentId) {
        public static NotificationDto from(Notification n) {
            UUID incidentId = n.getIncident() == null ? null : n.getIncident().getPublicId();
            return new NotificationDto(n.getPublicId(), n.getMessage(), n.isReadFlag(), n.getCreatedAt(), incidentId);
        }
    }

    public record UnreadCount(long unread) {
    }
}
