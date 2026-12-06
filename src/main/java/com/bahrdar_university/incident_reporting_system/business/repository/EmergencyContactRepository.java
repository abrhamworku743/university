package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.EmergencyContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, Long> {
    List<EmergencyContact> findByActiveTrueOrderByPriorityOrderAscNameAsc();
    List<EmergencyContact> findAllByOrderByPriorityOrderAscNameAsc();
    Optional<EmergencyContact> findByPublicId(UUID publicId);
}
