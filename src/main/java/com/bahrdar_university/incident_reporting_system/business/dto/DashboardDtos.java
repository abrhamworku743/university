package com.bahrdar_university.incident_reporting_system.business.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DashboardDtos {

    private DashboardDtos() {
    }

    public record Totals(long total, long open, long awaitingAction, long resolved, long closed, long criticalOpen,
                         long createdToday) {
    }

    public record MonthCount(String month, long count) {
    }

    public record OfficerWorkload(UUID officerId, String fullName, long active, long resolved, long closed) {
    }

    /** Role-aware: fields that do not apply to a role are empty/null. */
    public record Dashboard(String role, Totals totals, Map<String, Long> byStatus, Map<String, Long> byPriority,
                            Map<String, Long> byCategory, List<IncidentDtos.Summary> recent,
                            List<MonthCount> monthlyTrend, List<OfficerWorkload> officerWorkload,
                            Double avgResolutionHours, long unreadNotifications, Long activeUsers,
                            Long activeOfficers) {
    }
}
