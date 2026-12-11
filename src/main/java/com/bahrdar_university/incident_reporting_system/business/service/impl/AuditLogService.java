package com.bahrdar_university.incident_reporting_system.business.service.impl;
//ይህ የጃቫ (Java - Spring Boot) ኮድ የባህር ዳር ዩኒቨርሲቲ የአደጋ ወይም የክስተት ሪፖርት ማድረጊያ ሲስተም (incident_reporting_system) አካል ሲሆን፣ በሲስተሙ ውስጥ የሚደረጉ ማንኛውንም እንቅስቃሴዎች መዝግቦ ለመያዝ (Audit Logging) እና መልሶ ለመፈለግ የሚያገለግል AuditLogService የተባለ ክፍል (Class) ነው።
import com.bahrdar_university.incident_reporting_system.business.dto.AuditLogDtos.AuditLogDto;
import com.bahrdar_university.incident_reporting_system.business.dto.PageResponse;
import com.bahrdar_university.incident_reporting_system.business.entity.AuditLog;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.repository.AuditLogRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IAuditLogService;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@AllArgsConstructor
@Service
public class AuditLogService implements IAuditLogService {

    private final AuditLogRepository auditLogs;

    @Override
    @Transactional
    public void record(User actor, String action, String entityType, String entityId, String details) {
        record(actor, action, entityType, entityId, details, resolveClientIp());
    }

    @Override
    @Transactional
    public void record(User actor, String action, String entityType, String entityId, String details, String ipAddress) {
        if (action == null || action.isBlank() || entityType == null || entityType.isBlank()) {
            return;
        }
        auditLogs.save(AuditLog.of(actor, action.trim(), entityType.trim(), entityId, details, ipAddress));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogDto> search(String action, String entityType, String entityId, int page, int size) {
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        String act = clean(action);
        String type = clean(entityType);
        String id = clean(entityId);
        if (act == null && type == null && id == null) {
            return PageResponse.of(auditLogs.findAllByOrderByCreatedAtDescIdDesc(pr), AuditLogDto::from);
        }
        Specification<AuditLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (act != null) {
                predicates.add(cb.equal(cb.upper(root.get("action")), act.toUpperCase(Locale.ROOT)));
            }
            if (type != null) {
                predicates.add(cb.equal(cb.upper(root.get("entityType")), type.toUpperCase(Locale.ROOT)));
            }
            if (id != null) {
                predicates.add(cb.equal(root.get("entityId"), id));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return PageResponse.of(auditLogs.findAll(spec, pr), AuditLogDto::from);
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String resolveClientIp() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest req = servletAttrs.getRequest();
            String forwarded = req.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return req.getRemoteAddr();
        }
        return null;
    }
}
