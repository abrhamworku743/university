package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.EvidenceNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvidenceNoteRepository extends JpaRepository<EvidenceNote, Long> {

    @Query("""
            select e from EvidenceNote e
            join fetch e.recordedBy
            left join fetch e.verifiedBy
            where e.incident.id = :incidentId
            order by e.createdAt desc, e.id desc
            """)
    List<EvidenceNote> findByIncidentIdWithUsers(@Param("incidentId") Long incidentId);

    Optional<EvidenceNote> findByPublicIdAndIncidentId(UUID publicId, Long incidentId);
}
