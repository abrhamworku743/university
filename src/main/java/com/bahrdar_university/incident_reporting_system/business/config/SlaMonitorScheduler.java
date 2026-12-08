package com.bahrdar_university.incident_reporting_system.business.config;

import com.bahrdar_university.incident_reporting_system.business.service.interfaces.ISlaPolicyService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically scans open incidents for SLA escalation thresholds and resolution breaches,
 * sending alerts to administrators and assigned officers without duplicate spam.
 */
@AllArgsConstructor
@Component
@ConditionalOnProperty(name = "ucsirs.sla.monitor-enabled", havingValue = "true", matchIfMissing = true)
public class SlaMonitorScheduler {

    private static final Logger log = LoggerFactory.getLogger(SlaMonitorScheduler.class);

    private final ISlaPolicyService slaPolicyService;

    @Scheduled(fixedDelayString = "${ucsirs.sla.monitor-interval-ms:300000}")
    public void monitorSlaBreaches() {
        int notified = slaPolicyService.checkAndNotifyBreaches();
        if (notified > 0) {
            log.info("SLA monitor sent notifications for {} open incident(s).", notified);
        }
    }
}
