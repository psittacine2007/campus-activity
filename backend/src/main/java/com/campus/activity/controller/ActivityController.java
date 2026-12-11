package com.campus.activity.controller;

import com.campus.activity.auth.CurrentUser;
import com.campus.activity.common.ApiResponse;
import com.campus.activity.dto.ActivityQuery;
import com.campus.activity.dto.ActivityResponse;
import com.campus.activity.service.ActivityService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ActivityController {
    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/api/activities")
    public ApiResponse<List<ActivityResponse>> list(ActivityQuery query,
                                                     @CurrentUser(required = false) Long userId) {
        return ApiResponse.success(activityService.list(query, userId));
    }

    @GetMapping("/api/activities/{id}")
    public ApiResponse<ActivityResponse> detail(@PathVariable Long id,
                                                 @CurrentUser(required = false) Long userId) {
        return ApiResponse.success(activityService.detail(id, userId));
    }

    @PostMapping("/api/activities/{id}/join")
    public ApiResponse<Boolean> join(@PathVariable Long id, @CurrentUser Long userId) {
        return ApiResponse.success("报名成功", activityService.join(id, userId));
    }

    @DeleteMapping("/api/activities/{id}/join")
    public ApiResponse<Boolean> cancel(@PathVariable Long id, @CurrentUser Long userId) {
        return ApiResponse.success("已取消报名", activityService.cancel(id, userId));
    }

    @GetMapping("/api/users/me/activities")
    public ApiResponse<List<ActivityResponse>> myActivities(@CurrentUser Long userId,
                                                             @RequestParam(required = false) String status) {
        return ApiResponse.success(activityService.myActivities(userId, status));
    }
}
