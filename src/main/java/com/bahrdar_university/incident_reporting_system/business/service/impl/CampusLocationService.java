package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.dto.CampusLocationDtos.*;
import com.bahrdar_university.incident_reporting_system.business.entity.CampusLocation;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.repository.CampusLocationRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IAuditLogService;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.ICampusLocationService;
import com.bahrdar_university.incident_reporting_system.security.AccessPolicy;
import com.bahrdar_university.incident_reporting_system.security.CurrentUser;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@AllArgsConstructor
@Service
public class CampusLocationService implements ICampusLocationService {

    private final CampusLocationRepository locations;
    private final CurrentUser currentUser;
    private final IAuditLogService auditLog;

    @Override
    @Transactional(readOnly = true)
    public List<CampusLocationDto> list(boolean includeInactive) {
        List<CampusLocation> list = includeInactive
                ? locations.findAllByOrderByNameAsc()
                : locations.findByActiveTrueOrderByNameAsc();
        return list.stream().map(CampusLocationDto::from).toList();
    }

    @Override
    @Transactional
    public CampusLocationDto create(UserPrincipal principal, CampusLocationRequest req) {
        User admin = currentUser.load(principal);
        AccessPolicy.requireAdmin(admin, "Only administrators can manage campus locations.");
        validateCoordinates(req.latitude(), req.longitude());

        String code = req.code().trim().toUpperCase(Locale.ROOT);
        String name = req.name().trim();
        if (locations.existsByCodeIgnoreCase(code)) {
            throw ApiException.conflict("A campus location with this code already exists.");
        }
        if (locations.existsByNameIgnoreCase(name)) {
            throw ApiException.conflict("A campus location with this name already exists.");
        }

        CampusLocation loc = new CampusLocation();
        applyFields(loc, code, name, req);
        loc.setActive(req.active() == null || req.active());
        CampusLocation saved = locations.save(loc);
        auditLog.record(admin, "CAMPUS_LOCATION_CREATED", "CAMPUS_LOCATION",
                saved.getPublicId().toString(), "Created location " + saved.getCode());
        return CampusLocationDto.from(saved);
    }

    @Override
    @Transactional
    public CampusLocationDto update(UserPrincipal principal, UUID id, CampusLocationRequest req) {
        User admin = currentUser.load(principal);
        AccessPolicy.requireAdmin(admin, "Only administrators can manage campus locations.");
        validateCoordinates(req.latitude(), req.longitude());

        CampusLocation loc = locations.findByPublicId(id)
                .orElseThrow(() -> ApiException.notFound("Campus location not found."));
        String code = req.code().trim().toUpperCase(Locale.ROOT);
        String name = req.name().trim();
        if (locations.existsByCodeIgnoreCaseAndIdNot(code, loc.getId())) {
            throw ApiException.conflict("A campus location with this code already exists.");
        }
        if (locations.existsByNameIgnoreCaseAndIdNot(name, loc.getId())) {
            throw ApiException.conflict("A campus location with this name already exists.");
        }

        applyFields(loc, code, name, req);
        if (req.active() != null) {
            loc.setActive(req.active());
        }
        CampusLocation saved = locations.save(loc);
        auditLog.record(admin, "CAMPUS_LOCATION_UPDATED", "CAMPUS_LOCATION",
                saved.getPublicId().toString(), "Updated location " + saved.getCode());
        return CampusLocationDto.from(saved);
    }

    @Override
    @Transactional
    public void delete(UserPrincipal principal, UUID id) {
        User admin = currentUser.load(principal);
        AccessPolicy.requireAdmin(admin, "Only administrators can manage campus locations.");
        CampusLocation loc = locations.findByPublicId(id)
                .orElseThrow(() -> ApiException.notFound("Campus location not found."));
        loc.setActive(false);
        locations.save(loc);
        auditLog.record(admin, "CAMPUS_LOCATION_DEACTIVATED", "CAMPUS_LOCATION",
                loc.getPublicId().toString(), "Deactivated location " + loc.getCode());
    }

    @Override
    @Transactional(readOnly = true)
    public NearestLocationDto findNearest(double latitude, double longitude) {
        validateCoordinates(latitude, longitude);
        return locations.findByActiveTrueOrderByNameAsc().stream()
                .filter(CampusLocation::hasCoordinates)
                .map(loc -> new NearestLocationDto(CampusLocationDto.from(loc),
                        Math.round(loc.distanceKmTo(latitude, longitude) * 1000.0) / 1000.0))
                .min(Comparator.comparingDouble(NearestLocationDto::distanceKm))
                .orElseThrow(() -> ApiException.notFound("No geocoded campus locations are configured."));
    }

    private static void applyFields(CampusLocation loc, String code, String name, CampusLocationRequest req) {
        loc.setCode(code);
        loc.setName(name);
        loc.setBuildingOrZone(clean(req.buildingOrZone()));
        loc.setDescription(clean(req.description()));
        loc.setLatitude(req.latitude());
        loc.setLongitude(req.longitude());
    }

    private static void validateCoordinates(Double lat, Double lon) {
        if ((lat == null) != (lon == null)) {
            throw ApiException.badRequest("Provide both latitude and longitude.");
        }
        if (lat != null && (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0)) {
            throw ApiException.badRequest("Coordinates are out of valid range.");
        }
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
