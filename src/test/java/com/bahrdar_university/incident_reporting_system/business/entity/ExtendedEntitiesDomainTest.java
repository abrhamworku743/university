package com.bahrdar_university.incident_reporting_system.business.entity;

import com.bahrdar_university.incident_reporting_system.business.enums.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ExtendedEntitiesDomainTest {

    @Test
    void campusLocationCalculatesHaversineDistance() {
        CampusLocation lib = new CampusLocation();
        lib.setLatitude(11.5975);
        lib.setLongitude(37.3955);

        assertThat(lib.hasCoordinates()).isTrue();
        assertThat(lib.distanceKmTo(11.5975, 37.3955)).isCloseTo(0.0, within(0.0001));
        assertThat(lib.distanceKmTo(11.6075, 37.3955)).isCloseTo(1.1119, within(0.02));

        CampusLocation noCoords = new CampusLocation();
        assertThat(noCoords.hasCoordinates()).isFalse();
        assertThat(noCoords.distanceKmTo(11.5975, 37.3955)).isNull();
    }

    @Test
    void slaPolicyDetectsResolutionBreachesAndEscalationDue() {
        SlaPolicy policy = new SlaPolicy();
        policy.setPriority(Priority.HIGH);
        policy.setResponseTargetMinutes(30);
        policy.setEscalationMinutes(60);
        policy.setResolutionTargetMinutes(120);

        LocalDateTime created = LocalDateTime.of(2026, 12, 1, 8, 0);
        Incident open = new Incident();
        open.setCreatedAt(created);
        open.setStatus(IncidentStatus.IN_PROGRESS);

        assertThat(policy.isEscalationDue(open, created.plusMinutes(61))).isTrue();
        assertThat(policy.isResolutionBreached(open, created.plusMinutes(90))).isFalse();
        assertThat(policy.isResolutionBreached(open, created.plusMinutes(121))).isTrue();

        open.setStatus(IncidentStatus.RESOLVED);
        assertThat(policy.isResolutionBreached(open, created.plusMinutes(500))).isFalse();
        assertThat(policy.isEscalationDue(open, created.plusMinutes(500))).isFalse();
    }

    @Test
    void responderShiftChecksOverlapAndActiveWindow() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 8, 8, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 8, 16, 0);

        ResponderShift shift = new ResponderShift();
        shift.setShiftStart(start);
        shift.setShiftEnd(end);
        shift.setStatus(ShiftStatus.SCHEDULED);

        assertThat(shift.overlaps(start.plusHours(2), end.plusHours(2))).isTrue();
        assertThat(shift.overlaps(end, end.plusHours(4))).isFalse();
        assertThat(shift.isCurrentlyActive(start.plusHours(1))).isTrue();
        assertThat(shift.isCurrentlyActive(end.plusMinutes(1))).isFalse();

        shift.setStatus(ShiftStatus.CANCELLED);
        assertThat(shift.overlaps(start.plusHours(1), end.minusHours(1))).isFalse();
    }

    @Test
    void safetyAnnouncementRespectsActiveRoleAndExpiry() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 8, 12, 0);
        SafetyAnnouncement ann = new SafetyAnnouncement();
        ann.setActive(true);
        ann.setTargetRole(Role.USER);
        ann.setExpiresAt(now.plusHours(2));

        assertThat(ann.isCurrentlyVisible(now, Role.USER)).isTrue();
        assertThat(ann.isCurrentlyVisible(now, Role.OFFICER)).isFalse();
        assertThat(ann.isCurrentlyVisible(now.plusHours(3), Role.USER)).isFalse();
    }

    @Test
    void collaborationAndAuditEntitiesEnforceStateTransitions() {
        User reporter = new User();
        reporter.setRole(Role.USER);
        User officer = new User();
        officer.setRole(Role.OFFICER);

        IncidentComment internal = new IncidentComment();
        internal.setInternalOnly(true);
        assertThat(internal.isVisibleTo(reporter)).isFalse();
        assertThat(internal.isVisibleTo(officer)).isTrue();
        internal.editBody("  Updated note  ");
        assertThat(internal.getBody()).isEqualTo("Updated note");
        assertThat(internal.isEdited()).isTrue();

        Incident inc = new Incident();
        inc.setStatus(IncidentStatus.IN_PROGRESS);
        assertThat(IncidentFeedback.canSubmitFor(inc)).isFalse();
        inc.setStatus(IncidentStatus.RESOLVED);
        assertThat(IncidentFeedback.canSubmitFor(inc)).isTrue();

        EvidenceNote evidence = new EvidenceNote();
        evidence.markVerified(officer);
        assertThat(evidence.isVerified()).isTrue();
        assertThat(evidence.getVerifiedBy()).isEqualTo(officer);
        assertThat(evidence.getVerifiedAt()).isNotNull();

        IncidentEscalation escalation = new IncidentEscalation();
        escalation.acknowledge(officer);
        assertThat(escalation.isAcknowledged()).isTrue();
        assertThat(escalation.getAcknowledgedBy()).isEqualTo(officer);

        ResponderDevice device = new ResponderDevice();
        device.touch();
        assertThat(device.isActive()).isTrue();
        device.deactivate();
        assertThat(device.isActive()).isFalse();

        String longDetails = "x".repeat(1200);
        AuditLog log = AuditLog.of(officer, "TEST", "INCIDENT", "id-1", longDetails, "127.0.0.1");
        assertThat(log.getDetails()).hasSize(1000);
        assertThat(log.getActorRole()).isEqualTo("OFFICER");
    }
}
