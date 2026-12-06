package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.ResponderOpsDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface IResponderDeviceService {
    List<DeviceDto> myDevices(UserPrincipal principal);
    List<DeviceDto> allActiveDevices();
    DeviceDto register(UserPrincipal principal, DeviceRegisterRequest request);
    DeviceDto heartbeat(UserPrincipal principal, UUID deviceId);
    void deactivate(UserPrincipal principal, UUID deviceId);
}
