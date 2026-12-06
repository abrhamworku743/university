package com.bahrdar_university.incident_reporting_system.business.entity;

import com.bahrdar_university.incident_reporting_system.business.enums.IncidentStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Priority;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sla_policies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SlaPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId = UUID.randomUUID();

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private IncidentCategory category;

    @Column(name = "response_target_minutes", nullable = false)
    private int responseTargetMinutes;

    @Column(name = "resolution_target_minutes", nullable = false)
    private int resolutionTargetMinutes;

    @Column(name = "escalation_minutes", nullable = false)
    private int escalationMinutes;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        if (publicId == null) {
            publicId = UUID.randomUUID();
        }
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public LocalDateTime responseDeadline(LocalDateTime reportedAt) {
        return reportedAt.plusMinutes(responseTargetMinutes);
    }

    public LocalDateTime resolutionDeadline(LocalDateTime reportedAt) {
        return reportedAt.plusMinutes(resolutionTargetMinutes);
    }

    public LocalDateTime escalationDeadline(LocalDateTime reportedAt) {
        return reportedAt.plusMinutes(escalationMinutes);
    }

    public boolean isResolutionBreached(Incident incident, LocalDateTime now) {
        if (incident == null || incident.getCreatedAt() == null) {
            return false;
        }
        if (incident.getStatus() == IncidentStatus.RESOLVED || incident.getStatus() == IncidentStatus.CLOSED) {
            return false;
        }
        return now.isAfter(resolutionDeadline(incident.getCreatedAt()));
    }

    public boolean isEscalationDue(Incident incident, LocalDateTime now) {
        if (incident == null || incident.getCreatedAt() == null) {
            return false;
        }
        if (!IncidentStatus.OPEN.contains(incident.getStatus())) {
            return false;
        }
        return now.isAfter(escalationDeadline(incident.getCreatedAt()));
    }
}
