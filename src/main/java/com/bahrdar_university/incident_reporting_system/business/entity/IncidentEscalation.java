package com.bahrdar_university.incident_reporting_system.business.entity;

import com.bahrdar_university.incident_reporting_system.business.enums.Priority;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "incident_escalations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IncidentEscalation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "escalation_id")
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false, updatable = false)
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "escalated_by", nullable = false, updatable = false)
    private User escalatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalated_to")
    private User escalatedTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_priority", nullable = false, length = 20)
    private Priority previousPriority;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_priority", nullable = false, length = 20)
    private Priority newPriority;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(nullable = false)
    private boolean acknowledged = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acknowledged_by")
    private User acknowledgedBy;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (publicId == null) {
            publicId = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
    }

    public void acknowledge(User actor) {
        this.acknowledged = true;
        this.acknowledgedBy = actor;
        this.acknowledgedAt = LocalDateTime.now();
    }
}
