package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.CampusLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CampusLocationRepository extends JpaRepository<CampusLocation, Long> {
    List<CampusLocation> findByActiveTrueOrderByNameAsc();
    List<CampusLocation> findAllByOrderByNameAsc();
    Optional<CampusLocation> findByPublicId(UUID publicId);
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
