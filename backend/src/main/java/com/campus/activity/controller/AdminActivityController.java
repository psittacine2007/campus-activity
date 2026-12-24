package com.campus.activity.controller;

import com.campus.activity.auth.CurrentUser;
import com.campus.activity.common.ApiResponse;
import com.campus.activity.common.BusinessException;
import com.campus.activity.dto.ActivityResponse;
import com.campus.activity.dto.ActivitySaveRequest;
import com.campus.activity.service.ActivityService;
import com.campus.activity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 管理员活动管理接口。
 * 权限：未登录返回 401；已登录但不是管理员返回 403。
 */
@RestController
@RequestMapping("/api/admin/activities")
public class AdminActivityController {

    private final ActivityService activityService;
    private final UserService userService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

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

    /**
     * 管理员上传活动封面，返回可直接用于 activity.image 的站内路径。
     * 文件保存到 app.upload.dir/activities 下，由 WebConfig 映射为 /uploads/**。
     */
    @PostMapping("/upload")
    public ApiResponse<String> upload(@CurrentUser Long userId,
                                      @RequestParam("file") MultipartFile file) {
        userService.requireAdmin(userId);
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("请选择封面图片");
        }
        if (file.getSize() > 8L * 1024 * 1024) {
            throw BusinessException.badRequest("封面图片不能超过 8MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw BusinessException.badRequest("文件不是图片");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot).toLowerCase(Locale.ROOT) : "";
        if (!Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif").contains(ext)) {
            throw BusinessException.badRequest("仅支持 JPG、PNG、WebP、GIF 图片");
        }
        try {
            Path dir = Paths.get(uploadDir, "activities").toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            file.transferTo(dir.resolve(filename).toFile());
            return ApiResponse.success("封面上传成功", "/uploads/activities/" + filename);
        } catch (IOException exception) {
            throw new IllegalStateException("封面上传失败", exception);
        }
    }
}
