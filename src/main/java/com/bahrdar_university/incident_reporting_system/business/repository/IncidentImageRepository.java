package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentImageRepository extends JpaRepository<IncidentImage, Long> {

    List<IncidentImage> findByIncidentIdOrderByIdAsc(Long incidentId);

    Optional<IncidentImage> findByIdAndIncidentId(Long id, Long incidentId);

    Optional<IncidentImage> findByPublicIdAndIncidentId(UUID publicId, Long incidentId);
}
