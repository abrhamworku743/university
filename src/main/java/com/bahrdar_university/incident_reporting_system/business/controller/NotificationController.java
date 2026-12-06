package com.bahrdar_university.incident_reporting_system.business.controller;

import com.bahrdar_university.incident_reporting_system.business.dto.NotificationDtos.NotificationDto;
import com.bahrdar_university.incident_reporting_system.business.dto.NotificationDtos.UnreadCount;
import com.bahrdar_university.incident_reporting_system.business.dto.PageResponse;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;
import com.bahrdar_university.incident_reporting_system.business.service.interfaces.INotificationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
@AllArgsConstructor
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final INotificationService service;
    @GetMapping
    public PageResponse<NotificationDto> list(@AuthenticationPrincipal UserPrincipal principal,
                                              @RequestParam(defaultValue = "false") boolean unreadOnly,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return service.list(principal.getId(), unreadOnly, page, size);
    }

    @GetMapping("/unread-count")
    public UnreadCount unreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        return service.unreadCount(principal.getId());
    }

    @PostMapping("/{id}/read")
    public NotificationDto markRead(@AuthenticationPrincipal UserPrincipal principal,
                                    @PathVariable UUID id) {
        return service.markRead(principal.getId(), id);
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal UserPrincipal principal) {
        service.markAllRead(principal.getId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserPrincipal principal,
                                       @PathVariable UUID id) {
        service.delete(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAll(@AuthenticationPrincipal UserPrincipal principal) {
        service.deleteAll(principal.getId());
        return ResponseEntity.noContent().build();
    }
}
