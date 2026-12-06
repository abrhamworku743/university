package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.IncidentComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentCommentRepository extends JpaRepository<IncidentComment, Long> {

    @Query("""
            select c from IncidentComment c
            join fetch c.author
            where c.incident.id = :incidentId
              and (:includeInternal = true or c.internalOnly = false)
            order by c.createdAt asc, c.id asc
            """)
    List<IncidentComment> findVisibleComments(@Param("incidentId") Long incidentId,
                                              @Param("includeInternal") boolean includeInternal);

    Optional<IncidentComment> findByPublicIdAndIncidentId(UUID publicId, Long incidentId);
}
