package com.bahrdar_university.incident_reporting_system.business.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailNotificationServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendsPasswordResetEmailUsingConfiguredAdminSender() {
        EmailNotificationService service = new EmailNotificationService(
                mailSender, true, "admin.support@gmail.com", "smtp.gmail.com", "admin.support@gmail.com");

        boolean sent = service.sendPasswordResetEmail(
                "user@gmail.com", "Abebe Kebede", "482915", 15, true);

        assertThat(sent).isTrue();
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();
        assertThat(msg.getFrom()).isEqualTo("admin.support@gmail.com");
        assertThat(msg.getTo()).containsExactly("user@gmail.com");
        assertThat(msg.getSubject()).contains("Password Reset");
        assertThat(msg.getText()).contains("482915").contains("15 minutes");
    }

    @Test
    void returnsFalseWhenSmtpIsDisabled() {
        EmailNotificationService service = new EmailNotificationService(
                mailSender, false, "", "", "");

        assertThat(service.isConfigured()).isFalse();
        assertThat(service.sendPasswordResetEmail("user@gmail.com", "Abebe", "123456", 15, false)).isFalse();
    }
}
