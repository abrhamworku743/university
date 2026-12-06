package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IncidentFeedbackRepository extends JpaRepository<IncidentFeedback, Long> {

    @Query("""
            select f from IncidentFeedback f
            join fetch f.submittedBy
            where f.incident.id = :incidentId
            """)
    Optional<IncidentFeedback> findByIncidentIdWithUser(@Param("incidentId") Long incidentId);

    boolean existsByIncidentId(Long incidentId);

    @Query("select avg(f.rating) from IncidentFeedback f")
    Double findAverageRating();
}
