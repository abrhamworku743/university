package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IEmailNotificationService;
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
public class EmailNotificationService implements IEmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String fromAddress;
    private final String mailHost;
    private final String mailUsername;

    public EmailNotificationService(
            @Autowired(required = false) JavaMailSender mailSender,
            @Value("${ucsirs.mail.enabled:false}") boolean enabled,
            @Value("${ucsirs.mail.from:no-reply@bit.bdu.edu.et}") String fromAddress,
            @Value("${spring.mail.host:}") String mailHost) {
        this(mailSender, enabled, fromAddress, mailHost, "");
    }

    @Autowired
    public EmailNotificationService(
            @Autowired(required = false) JavaMailSender mailSender,
            @Value("${ucsirs.mail.enabled:false}") boolean enabled,
            @Value("${ucsirs.mail.from:no-reply@bit.bdu.edu.et}") String fromAddress,
            @Value("${spring.mail.host:}") String mailHost,
            @Value("${spring.mail.username:}") String mailUsername) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.fromAddress = fromAddress;
        this.mailHost = mailHost;
        this.mailUsername = mailUsername;
    }

    public boolean isConfigured() {
        return enabled && mailSender != null && mailHost != null && !mailHost.isBlank();
    }

    @Async
    public void sendIncidentAlert(String toEmail, String recipientName, String reference, String message) {
        if (!isConfigured() || toEmail == null || toEmail.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(resolveFromAddress());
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

    /** Sends a password reset code directly to the user's email address using the configured SMTP sender. */
    public boolean sendPasswordResetEmail(String toEmail, String recipientName, String resetCode,
                                          int expiryMinutes, boolean triggeredByAdmin) {
        if (!isConfigured() || toEmail == null || toEmail.isBlank()) {
            log.warn("Password reset email NOT sent to {} because SMTP mail is disabled or not configured.", toEmail);
            return false;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(resolveFromAddress());
            mail.setTo(toEmail);
            mail.setSubject("[BiT UCSIRS] Password Reset Verification Code");
            String greeting = recipientName != null && !recipientName.isBlank() ? "Hello " + recipientName + "," : "Hello,";
            String intro = triggeredByAdmin
                    ? "An administrator has sent you a password reset code for your BiT UCSIRS account."
                    : "We received a request to reset the password for your BiT UCSIRS account.";
            mail.setText(greeting + "\n\n"
                    + intro + "\n\n"
                    + "Your password reset code is: " + resetCode + "\n"
                    + "This code will expire in " + expiryMinutes + " minutes.\n\n"
                    + "Submit your email, this code, and your new password at POST /api/auth/reset-password "
                    + "(or in the Reset Password screen).\n\n"
                    + "If you did not request this, you can safely ignore this email.\n\n"
                    + "--\nBahir Dar Institute of Technology (BiT) · Campus Safety & Incident Reporting System");
            mailSender.send(mail);
            return true;
        } catch (Exception ex) {
            log.warn("Could not send password reset email to {}: {}", toEmail, ex.getMessage());
            return false;
        }
    }

    private String resolveFromAddress() {
        if (fromAddress != null && !fromAddress.isBlank()) {
            return fromAddress.trim();
        }
        if (mailUsername != null && !mailUsername.isBlank()) {
            return mailUsername.trim();
        }
        return "no-reply@bit.bdu.edu.et";
    }
}
