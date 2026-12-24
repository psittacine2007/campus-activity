package com.campus.activity.controller;

import com.campus.activity.auth.CurrentUser;
import com.campus.activity.common.ApiResponse;
import com.campus.activity.dto.ActivityResponse;
import com.campus.activity.dto.ActivitySaveRequest;
import com.campus.activity.service.ActivityService;
import com.campus.activity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理员活动管理接口。
 * 权限：未登录返回 401；已登录但不是管理员返回 403。
 */
@RestController
@RequestMapping("/api/admin/activities")
public class AdminActivityController {

    private final ActivityService activityService;
    private final UserService userService;

    public AdminActivityController(ActivityService activityService, UserService userService) {
        this.activityService = activityService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<List<ActivityResponse>> list(@CurrentUser Long userId) {
        userService.requireAdmin(userId);
        return ApiResponse.success(activityService.adminList());
    }

    @PostMapping
    public ApiResponse<ActivityResponse> create(@CurrentUser Long userId,
                                                @Valid @RequestBody ActivitySaveRequest req) {
        userService.requireAdmin(userId);
        return ApiResponse.success("活动已创建", activityService.create(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<ActivityResponse> update(@CurrentUser Long userId,
                                                @PathVariable Long id,
                                                @Valid @RequestBody ActivitySaveRequest req) {
        userService.requireAdmin(userId);
        return ApiResponse.success("活动已更新", activityService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@CurrentUser Long userId, @PathVariable Long id) {
        userService.requireAdmin(userId);
        return ApiResponse.success("活动已删除", activityService.delete(id));
    }
}
