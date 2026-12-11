package com.campus.activity.controller;

import com.campus.activity.auth.CurrentUser;
import com.campus.activity.common.ApiResponse;
import com.campus.activity.dto.UserUpdateRequest;
import com.campus.activity.entity.User;
import com.campus.activity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<User> me(@CurrentUser(required = true) Long userId) {
        return ApiResponse.success(userService.getById(userId.intValue()));
    }

    @PutMapping("/me")
    public ApiResponse<User> updateMe(@CurrentUser(required = true) Long userId,
                                      @Valid @RequestBody UserUpdateRequest req) {
        return ApiResponse.success(userService.updateProfile(userId.intValue(), req));
    }
}