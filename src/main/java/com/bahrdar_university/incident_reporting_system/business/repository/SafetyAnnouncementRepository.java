package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.SafetyAnnouncement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SafetyAnnouncementRepository extends JpaRepository<SafetyAnnouncement, Long> {

    @Query("""
            select a from SafetyAnnouncement a
            join fetch a.publishedBy
            left join fetch a.campusLocation
            where a.active = true
            order by a.createdAt desc, a.id desc
            """)
    List<SafetyAnnouncement> findActiveWithDetails();

    @Query("""
            select a from SafetyAnnouncement a
            join fetch a.publishedBy
            left join fetch a.campusLocation
            order by a.createdAt desc, a.id desc
            """)
    List<SafetyAnnouncement> findAllWithDetails();

    Optional<SafetyAnnouncement> findByPublicId(UUID publicId);
}
