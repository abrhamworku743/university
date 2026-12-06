package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.entity.ResponderDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResponderDeviceRepository extends JpaRepository<ResponderDevice, Long> {

    List<ResponderDevice> findByUserIdOrderByUpdatedAtDesc(Long userId);

    @Query("""
            select d from ResponderDevice d
            join fetch d.user
            where d.active = true
            order by d.lastSeenAt desc
            """)
    List<ResponderDevice> findActiveWithUser();

    Optional<ResponderDevice> findByDeviceToken(String deviceToken);

    Optional<ResponderDevice> findByPublicIdAndUserId(UUID publicId, Long userId);

    Optional<ResponderDevice> findByPublicId(UUID publicId);
}
