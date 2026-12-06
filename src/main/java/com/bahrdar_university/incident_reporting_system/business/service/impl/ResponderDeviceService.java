package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.dto.ResponderOpsDtos.*;
import com.bahrdar_university.incident_reporting_system.business.entity.ResponderDevice;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.repository.ResponderDeviceRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IAuditLogService;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IResponderDeviceService;
import com.bahrdar_university.incident_reporting_system.security.AccessPolicy;
import com.bahrdar_university.incident_reporting_system.security.CurrentUser;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class ResponderDeviceService implements IResponderDeviceService {

    private final ResponderDeviceRepository devices;
    private final CurrentUser currentUser;
    private final IAuditLogService auditLog;

    @Override
    @Transactional(readOnly = true)
    public List<DeviceDto> myDevices(UserPrincipal principal) {
        User user = currentUser.load(principal);
        AccessPolicy.requireStaff(user, "Only security staff can manage responder devices.");
        return devices.findByUserIdOrderByUpdatedAtDesc(user.getId()).stream()
                .map(DeviceDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeviceDto> allActiveDevices() {
        return devices.findActiveWithUser().stream()
                .map(DeviceDto::from)
                .toList();
    }

    @Override
    @Transactional
    public DeviceDto register(UserPrincipal principal, DeviceRegisterRequest req) {
        User user = currentUser.load(principal);
        AccessPolicy.requireStaff(user, "Only security staff can register responder devices.");
        String token = req.deviceToken().trim();

        ResponderDevice device = devices.findByDeviceToken(token).orElse(null);
        if (device != null) {
            if (!device.getUser().getId().equals(user.getId())) {
                throw ApiException.conflict("This device token is already registered to another responder.");
            }
            device.setDeviceName(req.deviceName().trim());
            device.setPlatform(req.platform());
            device.touch();
            return DeviceDto.from(devices.save(device));
        }

        device = new ResponderDevice();
        device.setUser(user);
        device.setDeviceName(req.deviceName().trim());
        device.setPlatform(req.platform());
        device.setDeviceToken(token);
        device.touch();
        ResponderDevice saved = devices.save(device);
        auditLog.record(user, "RESPONDER_DEVICE_REGISTERED", "RESPONDER_DEVICE",
                saved.getPublicId().toString(), "Registered " + saved.getPlatform().name() + " device");
        return DeviceDto.from(saved);
    }

    @Override
    @Transactional
    public DeviceDto heartbeat(UserPrincipal principal, UUID deviceId) {
        User user = currentUser.load(principal);
        AccessPolicy.requireStaff(user, "Only security staff can update responder devices.");
        ResponderDevice device = devices.findByPublicIdAndUserId(deviceId, user.getId())
                .orElseThrow(() -> ApiException.notFound("Device not found."));
        device.touch();
        return DeviceDto.from(devices.save(device));
    }

    @Override
    @Transactional
    public void deactivate(UserPrincipal principal, UUID deviceId) {
        User user = currentUser.load(principal);
        AccessPolicy.requireStaff(user, "Only security staff can deactivate responder devices.");
        ResponderDevice device = AccessPolicy.isAdmin(user)
                ? devices.findByPublicId(deviceId).orElseThrow(() -> ApiException.notFound("Device not found."))
                : devices.findByPublicIdAndUserId(deviceId, user.getId())
                .orElseThrow(() -> ApiException.notFound("Device not found."));
        device.deactivate();
        devices.save(device);
        auditLog.record(user, "RESPONDER_DEVICE_DEACTIVATED", "RESPONDER_DEVICE",
                device.getPublicId().toString(), "Deactivated device " + device.getDeviceName());
    }
}
