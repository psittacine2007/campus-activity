package com.campus.activity.controller;

import com.campus.activity.auth.CurrentUser;
import com.campus.activity.common.ApiResponse;
import com.campus.activity.entity.Notification;
import com.campus.activity.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/api/users/me/notifications")
    public ApiResponse<List<Notification>> list(@CurrentUser Long userId) {
        return ApiResponse.success(notificationService.list(userId));
    }

    @GetMapping("/api/users/me/notifications/unread-count")
    public ApiResponse<Integer> unreadCount(@CurrentUser Long userId) {
        return ApiResponse.success(notificationService.unreadCount(userId));
    }

    @PutMapping("/api/users/me/notifications/{id}/read")
    public ApiResponse<Boolean> markRead(@CurrentUser Long userId, @PathVariable Long id) {
        return ApiResponse.success("通知已读", notificationService.markRead(id, userId));
    }

    @PutMapping("/api/users/me/notifications/read-all")
    public ApiResponse<Boolean> markAllRead(@CurrentUser Long userId) {
        return ApiResponse.success("全部通知已读", notificationService.markAllRead(userId));
    }
}
