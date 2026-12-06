package com.bahrdar_university.incident_reporting_system.security;

import com.bahrdar_university.incident_reporting_system.business.entity.Incident;
import com.bahrdar_university.incident_reporting_system.business.entity.User;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccessPolicyTest {

    private static User user(Long id, Role role) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        return u;
    }

    @Test
    void visibilityFollowsRoleAndOwnership() {
        User admin = user(1L, Role.ADMIN);
        User owner = user(2L, Role.USER);
        User otherUser = user(3L, Role.USER);
        User assignedOfficer = user(4L, Role.OFFICER);
        User otherOfficer = user(5L, Role.OFFICER);

        Incident incident = new Incident();
        incident.setReporter(owner);
        incident.setAssignedOfficer(assignedOfficer);

        assertThat(AccessPolicy.requireVisibleIncident(admin, incident)).isSameAs(incident);
        assertThat(AccessPolicy.requireVisibleIncident(owner, incident)).isSameAs(incident);
        assertThat(AccessPolicy.requireVisibleIncident(assignedOfficer, incident)).isSameAs(incident);

        assertThatThrownBy(() -> AccessPolicy.requireVisibleIncident(otherUser, incident))
                .isInstanceOf(ApiException.class)
                .hasMessage("Incident not found.");
        assertThatThrownBy(() -> AccessPolicy.requireVisibleIncident(otherOfficer, incident))
                .isInstanceOf(ApiException.class)
                .hasMessage("Incident not found.");
    }

    @Test
    void roleGuardsThrowForbidden() {
        User reporter = user(2L, Role.USER);
        assertThatThrownBy(() -> AccessPolicy.requireAdmin(reporter, "Admin only"))
                .isInstanceOf(ApiException.class)
                .hasMessage("Admin only");
        assertThatThrownBy(() -> AccessPolicy.requireStaff(reporter, "Staff only"))
                .isInstanceOf(ApiException.class)
                .hasMessage("Staff only");
    }
}
