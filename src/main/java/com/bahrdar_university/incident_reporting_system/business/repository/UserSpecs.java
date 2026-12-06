package com.bahrdar_university.incident_reporting_system.business.repository;

import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public final class UserSpecs {

    private UserSpecs() {
    }

    public static Specification<User> filter(String q, Role role, AccountStatus status) {
        return (root, query, cb) -> {
            Predicate p = cb.conjunction();
            if (role != null) {
                p = cb.and(p, cb.equal(root.get("role"), role));
            }
            if (status != null) {
                p = cb.and(p, cb.equal(root.get("accountStatus"), status));
            }
            if (q != null && !q.isBlank()) {
                String like = "%" + IncidentSpecs.escapeLike(q.trim().toLowerCase()) + "%";
                p = cb.and(p, cb.or(
                        cb.like(cb.lower(root.<String>get("fullName")), like, '\\'),
                        cb.like(cb.lower(root.<String>get("email")), like, '\\')));
            }
            return p;
        };
    }
}
