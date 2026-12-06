package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentEscalation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentEscalationRepository extends JpaRepository<IncidentEscalation, Long> {

    @Query("""
            select e from IncidentEscalation e
            join fetch e.escalatedBy
            left join fetch e.escalatedTo
            left join fetch e.acknowledgedBy
            where e.incident.id = :incidentId
            order by e.createdAt desc, e.id desc
            """)
    List<IncidentEscalation> findByIncidentIdWithUsers(@Param("incidentId") Long incidentId);

    Optional<IncidentEscalation> findByPublicIdAndIncidentId(UUID publicId, Long incidentId);

    long countByAcknowledgedFalse();
}
