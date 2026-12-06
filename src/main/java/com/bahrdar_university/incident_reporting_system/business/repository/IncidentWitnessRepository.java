package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentWitness;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentWitnessRepository extends JpaRepository<IncidentWitness, Long> {

    @Query("""
            select w from IncidentWitness w
            join fetch w.addedBy
            where w.incident.id = :incidentId
            order by w.createdAt asc, w.id asc
            """)
    List<IncidentWitness> findByIncidentIdWithUser(@Param("incidentId") Long incidentId);

    Optional<IncidentWitness> findByPublicIdAndIncidentId(UUID publicId, Long incidentId);
}
