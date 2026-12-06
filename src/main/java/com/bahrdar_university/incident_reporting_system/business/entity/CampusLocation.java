package com.bahrdar_university.incident_reporting_system.business.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "campus_locations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CampusLocation {

    private static final double EARTH_RADIUS_KM = 6371.0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId = UUID.randomUUID();

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(name = "building_or_zone", length = 120)
    private String buildingOrZone;

    @Column(length = 500)
    private String description;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "campusLocation", fetch = FetchType.LAZY)
    private List<ResponderShift> shifts = new ArrayList<>();

    @OneToMany(mappedBy = "campusLocation", fetch = FetchType.LAZY)
    private List<SafetyAnnouncement> announcements = new ArrayList<>();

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

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    /** Computes Haversine distance in kilometers from this campus location to the given GPS coordinates. */
    public Double distanceKmTo(double targetLat, double targetLon) {
        if (!hasCoordinates()) {
            return null;
        }
        double dLat = Math.toRadians(targetLat - latitude);
        double dLon = Math.toRadians(targetLon - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(targetLat))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }
}
