package com.bahrdar_university.incident_reporting_system.business.dto;

import com.bahrdar_university.incident_reporting_system.business.entity.CampusLocation;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public final class CampusLocationDtos {

    private CampusLocationDtos() {
    }

    public record CampusLocationDto(
            UUID id,
            String code,
            String name,
            String buildingOrZone,
            String description,
            Double latitude,
            Double longitude,
            boolean active,
            LocalDateTime updatedAt) {

        public static CampusLocationDto from(CampusLocation loc) {
            return new CampusLocationDto(
                    loc.getPublicId(),
                    loc.getCode(),
                    loc.getName(),
                    loc.getBuildingOrZone(),
                    loc.getDescription(),
                    loc.getLatitude(),
                    loc.getLongitude(),
                    loc.isActive(),
                    loc.getUpdatedAt());
        }
    }

    public record NearestLocationDto(CampusLocationDto location, double distanceKm) {
    }

    public record CampusLocationRequest(
            @NotBlank(message = "Location code is required") @Size(min = 2, max = 30) String code,
            @NotBlank(message = "Location name is required") @Size(min = 2, max = 120) String name,
            @Size(max = 120) String buildingOrZone,
            @Size(max = 500) String description,
            @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
            Boolean active) {
    }
}
