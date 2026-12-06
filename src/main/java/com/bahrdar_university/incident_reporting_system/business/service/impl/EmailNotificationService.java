package com.bahrdar_university.incident_reporting_system.business.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Best-effort async SMTP email notification sender for BiT UCSIRS.
 * Disabled by default unless ucsirs.mail.enabled=true and spring.mail.host is configured.
 */
@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String fromAddress;
    private final String mailHost;

    public EmailNotificationService(
            @Autowired(required = false) JavaMailSender mailSender,
            @Value("${ucsirs.mail.enabled:false}") boolean enabled,
            @Value("${ucsirs.mail.from:no-reply@bit.bdu.edu.et}") String fromAddress,
            @Value("${spring.mail.host:}") String mailHost) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.fromAddress = fromAddress;
        this.mailHost = mailHost;
    }

    @Async
    public void sendIncidentAlert(String toEmail, String recipientName, String reference, String message) {
        if (!enabled || mailSender == null || mailHost == null || mailHost.isBlank()
                || toEmail == null || toEmail.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromAddress);
            mail.setTo(toEmail);
            mail.setSubject("[BiT UCSIRS] Update on " + (reference != null ? reference : "Campus Incident"));
            String greeting = recipientName != null && !recipientName.isBlank() ? "Hello " + recipientName + "," : "Hello,";
            mail.setText(greeting + "\n\n" + message
                    + "\n\n--\nBahir Dar Institute of Technology (BiT) · Campus Safety & Incident Reporting System");
            mailSender.send(mail);
        } catch (Exception ex) {
            log.warn("Could not send email notification to {}: {}", toEmail, ex.getMessage());
        }
    }
}
