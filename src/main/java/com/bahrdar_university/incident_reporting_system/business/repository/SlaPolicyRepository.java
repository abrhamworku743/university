package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.SlaPolicy;
import com.bahrdar_university.incident_reporting_system.business.enums.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long> {

    @Query("""
            select p from SlaPolicy p
            left join fetch p.category
            order by p.priority desc, p.name asc
            """)
    List<SlaPolicy> findAllWithCategory();

    @Query("""
            select p from SlaPolicy p
            left join fetch p.category
            where p.active = true and p.priority = :priority
            order by case when p.category is not null then 0 else 1 end asc, p.id asc
            """)
    List<SlaPolicy> findActiveForPriority(@Param("priority") Priority priority);

    Optional<SlaPolicy> findByPublicId(UUID publicId);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
