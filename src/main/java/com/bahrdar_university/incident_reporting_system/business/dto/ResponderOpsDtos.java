package com.bahrdar_university.incident_reporting_system.business.dto;

import com.bahrdar_university.incident_reporting_system.business.entity.*;
import com.bahrdar_university.incident_reporting_system.business.enums.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.UUID;

public final class ResponderOpsDtos {

    private ResponderOpsDtos() {
    }

    // --- Responder Devices ---
    public record DeviceRegisterRequest(
            @NotBlank(message = "Device name is required") @Size(min = 2, max = 100) String deviceName,
            @NotNull(message = "Platform is required") DevicePlatform platform,
            @NotBlank(message = "Device token is required") @Size(min = 8, max = 255) String deviceToken) {
    }

    public record DeviceDto(
            UUID id,
            String userName,
            String deviceName,
            String platform,
            boolean active,
            LocalDateTime lastSeenAt,
            LocalDateTime createdAt) {

        public static DeviceDto from(ResponderDevice d) {
            return new DeviceDto(
                    d.getPublicId(),
                    d.getUser().getFullName(),
                    d.getDeviceName(),
                    d.getPlatform().name(),
                    d.isActive(),
                    d.getLastSeenAt(),
                    d.getCreatedAt());
        }
    }

    // --- Responder Shifts ---
    public record ShiftRequest(
            @NotNull(message = "Officer is required") UUID officerId,
            UUID campusLocationId,
            @NotNull(message = "Shift start is required") LocalDateTime shiftStart,
            @NotNull(message = "Shift end is required") LocalDateTime shiftEnd,
            @Size(max = 500) String notes) {
    }

    public record ShiftStatusRequest(@NotNull(message = "Status is required") ShiftStatus status) {
    }

    public record ShiftDto(
            UUID id,
            UUID officerId,
            String officerName,
            UUID campusLocationId,
            String campusLocationName,
            LocalDateTime shiftStart,
            LocalDateTime shiftEnd,
            String status,
            String statusLabel,
            String notes,
            LocalDateTime createdAt) {

        public static ShiftDto from(ResponderShift s) {
            return new ShiftDto(
                    s.getPublicId(),
                    s.getOfficer().getPublicId(),
                    s.getOfficer().getFullName(),
                    s.getCampusLocation() != null ? s.getCampusLocation().getPublicId() : null,
                    s.getCampusLocation() != null ? s.getCampusLocation().getName() : null,
                    s.getShiftStart(),
                    s.getShiftEnd(),
                    s.getStatus().name(),
                    s.getStatus().getLabel(),
                    s.getNotes(),
                    s.getCreatedAt());
        }
    }

    // --- Safety Announcements ---
    public record AnnouncementRequest(
            @NotBlank(message = "Title is required") @Size(min = 3, max = 160) String title,
            @NotBlank(message = "Message is required") @Size(min = 5, max = 3000) String message,
            @NotNull(message = "Severity is required") AnnouncementSeverity severity,
            Role targetRole,
            UUID campusLocationId,
            LocalDateTime expiresAt,
            Boolean active) {
    }

    public record AnnouncementDto(
            UUID id,
            String title,
            String message,
            String severity,
            String targetRole,
            String campusLocationName,
            String publishedByName,
            boolean active,
            LocalDateTime expiresAt,
            LocalDateTime createdAt) {

        public static AnnouncementDto from(SafetyAnnouncement a) {
            return new AnnouncementDto(
                    a.getPublicId(),
                    a.getTitle(),
                    a.getMessage(),
                    a.getSeverity().name(),
                    a.getTargetRole() != null ? a.getTargetRole().name() : null,
                    a.getCampusLocation() != null ? a.getCampusLocation().getName() : null,
                    a.getPublishedBy().getFullName(),
                    a.isActive(),
                    a.getExpiresAt(),
                    a.getCreatedAt());
        }
    }

    // --- SLA Policies ---
    public record SlaPolicyRequest(
            @NotBlank(message = "Policy name is required") @Size(min = 2, max = 120) String name,
            @NotNull(message = "Priority is required") Priority priority,
            Long categoryId,
            @Min(1) @Max(10080) int responseTargetMinutes,
            @Min(1) @Max(43200) int resolutionTargetMinutes,
            @Min(1) @Max(43200) int escalationMinutes,
            Boolean active) {
    }

    public record SlaPolicyDto(
            UUID id,
            String name,
            String priority,
            Long categoryId,
            String categoryName,
            int responseTargetMinutes,
            int resolutionTargetMinutes,
            int escalationMinutes,
            boolean active) {

        public static SlaPolicyDto from(SlaPolicy p) {
            return new SlaPolicyDto(
                    p.getPublicId(),
                    p.getName(),
                    p.getPriority().name(),
                    p.getCategory() != null ? p.getCategory().getId() : null,
                    p.getCategory() != null ? p.getCategory().getName() : null,
                    p.getResponseTargetMinutes(),
                    p.getResolutionTargetMinutes(),
                    p.getEscalationMinutes(),
                    p.isActive());
        }
    }

    public record IncidentSlaStatusDto(
            UUID incidentId,
            String reference,
            String policyName,
            LocalDateTime responseDeadline,
            LocalDateTime resolutionDeadline,
            LocalDateTime escalationDeadline,
            boolean resolutionBreached,
            boolean escalationDue) {
    }
}
