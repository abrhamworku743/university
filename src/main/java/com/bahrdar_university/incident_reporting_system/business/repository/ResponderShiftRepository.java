package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.ResponderShift;
import com.bahrdar_university.incident_reporting_system.business.enums.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResponderShiftRepository extends JpaRepository<ResponderShift, Long> {

    @Query("""
            select s from ResponderShift s
            join fetch s.officer
            left join fetch s.campusLocation
            join fetch s.createdBy
            where s.officer.id = :officerId
            order by s.shiftStart desc
            """)
    List<ResponderShift> findByOfficerIdWithDetails(@Param("officerId") Long officerId);

    @Query("""
            select s from ResponderShift s
            join fetch s.officer
            left join fetch s.campusLocation
            join fetch s.createdBy
            order by s.shiftStart desc
            """)
    List<ResponderShift> findAllWithDetails();

    @Query("""
            select s from ResponderShift s
            join fetch s.officer
            left join fetch s.campusLocation
            where s.status in ('SCHEDULED', 'ACTIVE')
              and s.shiftStart <= :now
              and s.shiftEnd >= :now
            order by s.shiftStart asc
            """)
    List<ResponderShift> findOnDutyAt(@Param("now") LocalDateTime now);

    List<ResponderShift> findByOfficerIdAndStatusNot(Long officerId, ShiftStatus excludedStatus);

    Optional<ResponderShift> findByPublicId(UUID publicId);
}
