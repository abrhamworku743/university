package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.dto.NotificationDtos.NotificationDto;
import com.bahrdar_university.incident_reporting_system.business.dto.NotificationDtos.UnreadCount;
import com.bahrdar_university.incident_reporting_system.business.dto.PageResponse;
import com.bahrdar_university.incident_reporting_system.business.entity.*;
import com.bahrdar_university.incident_reporting_system.business.enums.AccountStatus;
import com.bahrdar_university.incident_reporting_system.business.enums.Role;
import com.bahrdar_university.incident_reporting_system.business.entity.Incident;
import com.bahrdar_university.incident_reporting_system.business.entity.Notification;
import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.repository.NotificationRepository;
import com.bahrdar_university.incident_reporting_system.business.repository.UserRepository;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.IEmailNotificationService;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.INotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Service
public class NotificationService implements INotificationService {

    private final NotificationRepository notifications;
    private final UserRepository users;
    private final IEmailNotificationService emailService;

    public NotificationService(NotificationRepository notifications, UserRepository users) {
        this(notifications, users, null);
    }

    @Autowired
    public NotificationService(NotificationRepository notifications, UserRepository users,
                               IEmailNotificationService emailService) {
        this.notifications = notifications;
        this.users = users;
        this.emailService = emailService;
    }

    /** Creates an in-app notification inside the caller's transaction and dispatches optional email after commit. */
    public void notifyUser(User user, Incident incident, String message) {
        if (user == null) {
            return;
        }
        String text = message.length() > 500 ? message.substring(0, 497) + "..." : message;
        notifications.save(new Notification(user, incident, text));
        dispatchEmailAfterCommit(user.getEmail(), user.getFullName(),
                incident != null ? incident.getReference() : null, text);
    }

    private void dispatchEmailAfterCommit(String toEmail, String fullName, String reference, String text) {
        if (emailService == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    emailService.sendIncidentAlert(toEmail, fullName, reference, text);
                }
            });
        } else {
            emailService.sendIncidentAlert(toEmail, fullName, reference, text);
        }
    }

    /** Notifies every active administrator except the person who caused the event. */
    public void notifyAdmins(Incident incident, Long excludeUserId, String message) {
        for (User admin : users.findByRoleAndAccountStatus(Role.ADMIN, AccountStatus.ACTIVE)) {
            if (!admin.getId().equals(excludeUserId)) {
                notifyUser(admin, incident, message);
            }
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationDto> list(Long userId, boolean unreadOnly, int page, int size) {
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        var result = unreadOnly
                ? notifications.findByUserIdAndReadFlagFalseOrderByCreatedAtDescIdDesc(userId, pr)
                : notifications.findByUserIdOrderByCreatedAtDescIdDesc(userId, pr);
        return PageResponse.of(result, NotificationDto::from);
    }

    @Transactional(readOnly = true)
    public UnreadCount unreadCount(Long userId) {
        return new UnreadCount(notifications.countByUserIdAndReadFlagFalse(userId));
    }

    @Transactional
    public NotificationDto markRead(Long userId, UUID notificationId) {
        Notification n = notifications.findByPublicIdAndUserId(notificationId, userId)
                .orElseThrow(() -> ApiException.notFound("Notification not found."));
        n.setReadFlag(true);
        return NotificationDto.from(notifications.save(n));
    }

    @Transactional
    public int markAllRead(Long userId) {
        return notifications.markAllRead(userId);
    }

    @Transactional
    public void delete(Long userId, UUID notificationId) {
        Notification n = notifications.findByPublicIdAndUserId(notificationId, userId)
                .orElseThrow(() -> ApiException.notFound("Notification not found."));
        notifications.delete(n);
    }

    @Transactional
    public int deleteAll(Long userId) {
        return notifications.deleteAllByUserId(userId);
    }
}