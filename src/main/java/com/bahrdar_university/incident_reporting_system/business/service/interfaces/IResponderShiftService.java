package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.ResponderOpsDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface IResponderShiftService {
    List<ShiftDto> list(UserPrincipal principal);
    List<ShiftDto> onDutyNow();
    ShiftDto schedule(UserPrincipal principal, ShiftRequest request);
    ShiftDto updateStatus(UserPrincipal principal, UUID shiftId, ShiftStatusRequest request);
}
