package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.dto.ResponderOpsDtos.*;
import com.bahrdar_university.incident_reporting_system.business.entity.CampusLocation;
import com.bahrdar_university.incident_reporting_system.business.entity.ResponderShift;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.enums.ShiftStatus;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.repository.CampusLocationRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.ResponderShiftRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IAuditLogService;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.INotificationService;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IResponderShiftService;
import com.bahrdar_university.incident_reporting_system.security.AccessPolicy;
import com.bahrdar_university.incident_reporting_system.security.CurrentUser;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class ResponderShiftService implements IResponderShiftService {

    private final ResponderShiftRepository shifts;
    private final UserRepository users;
    private final CampusLocationRepository locations;
    private final INotificationService notifications;
    private final IAuditLogService auditLog;
    private final CurrentUser currentUser;

    @Override
    @Transactional(readOnly = true)
    public List<ShiftDto> list(UserPrincipal principal) {
        User user = currentUser.load(principal);
        AccessPolicy.requireStaff(user, "Only security staff can view responder shifts.");
        List<ResponderShift> list = AccessPolicy.isAdmin(user)
                ? shifts.findAllWithDetails()
                : shifts.findByOfficerIdWithDetails(user.getId());
        return list.stream().map(ShiftDto::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftDto> onDutyNow() {
        return shifts.findOnDutyAt(LocalDateTime.now()).stream()
                .map(ShiftDto::from)
                .toList();
    }

    @Override
    @Transactional
    public ShiftDto schedule(UserPrincipal principal, ShiftRequest req) {
        User admin = currentUser.load(principal);
        AccessPolicy.requireAdmin(admin, "Only administrators can schedule responder shifts.");
        if (!req.shiftEnd().isAfter(req.shiftStart())) {
            throw ApiException.badRequest("Shift end time must be after shift start time.");
        }

        User officer = users.findByPublicId(req.officerId())
                .filter(u -> u.getRole() == Role.OFFICER && u.isActive())
                .orElseThrow(() -> ApiException.badRequest("The selected officer is not available."));

        boolean overlaps = shifts.findByOfficerIdAndStatusNot(officer.getId(), ShiftStatus.CANCELLED).stream()
                .anyMatch(existing -> existing.overlaps(req.shiftStart(), req.shiftEnd()));
        if (overlaps) {
            throw ApiException.conflict("This officer already has an overlapping shift during that time window.");
        }

        CampusLocation location = null;
        if (req.campusLocationId() != null) {
            location = locations.findByPublicId(req.campusLocationId())
                    .filter(CampusLocation::isActive)
                    .orElseThrow(() -> ApiException.badRequest("Selected campus location is not available."));
        }

        ResponderShift shift = new ResponderShift();
        shift.setOfficer(officer);
        shift.setCampusLocation(location);
        shift.setShiftStart(req.shiftStart());
        shift.setShiftEnd(req.shiftEnd());
        shift.setStatus(ShiftStatus.SCHEDULED);
        shift.setNotes(req.notes() == null || req.notes().isBlank() ? null : req.notes().trim());
        shift.setCreatedBy(admin);
        ResponderShift saved = shifts.save(shift);

        notifications.notifyUser(officer, null,
                "You have been scheduled for a duty shift starting " + saved.getShiftStart() + ".");
        auditLog.record(admin, "SHIFT_SCHEDULED", "RESPONDER_SHIFT",
                saved.getPublicId().toString(),
                "Scheduled shift for " + officer.getEmail());
        return ShiftDto.from(saved);
    }

    @Override
    @Transactional
    public ShiftDto updateStatus(UserPrincipal principal, UUID shiftId, ShiftStatusRequest req) {
        User actor = currentUser.load(principal);
        AccessPolicy.requireStaff(actor, "Only security staff can update shift status.");
        ResponderShift shift = shifts.findByPublicId(shiftId)
                .orElseThrow(() -> ApiException.notFound("Shift not found."));

        boolean isAdmin = AccessPolicy.isAdmin(actor);
        boolean isOwner = shift.getOfficer().getId().equals(actor.getId());
        if (!isAdmin && !isOwner) {
            throw ApiException.notFound("Shift not found.");
        }
        if (!isAdmin && req.status() == ShiftStatus.CANCELLED) {
            throw ApiException.forbidden("Only administrators can cancel a scheduled shift.");
        }
        if (shift.getStatus() == ShiftStatus.COMPLETED || shift.getStatus() == ShiftStatus.CANCELLED) {
            throw ApiException.conflict("Completed or cancelled shifts cannot be changed.");
        }
        if (req.status() == ShiftStatus.SCHEDULED) {
            throw ApiException.badRequest("Shift cannot be moved back to scheduled.");
        }

        shift.setStatus(req.status());
        ResponderShift saved = shifts.save(shift);
        auditLog.record(actor, "SHIFT_STATUS_UPDATED", "RESPONDER_SHIFT",
                saved.getPublicId().toString(), "Shift status -> " + req.status().name());
        return ShiftDto.from(saved);
    }
}
