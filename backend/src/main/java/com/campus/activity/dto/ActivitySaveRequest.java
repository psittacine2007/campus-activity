package com.campus.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 管理员新增/编辑活动使用的请求体。
 * startTime、endTime 使用 ISO-8601 本地时间，例如 2026-12-24T14:00:00。
 */
public class ActivitySaveRequest {

    @NotBlank(message = "活动标题不能为空")
    @Size(max = 100, message = "活动标题最多 100 个字符")
    private String title;

    @NotBlank(message = "活动类别不能为空")
    @Size(max = 30, message = "活动类别最多 30 个字符")
    private String category;

    @Size(max = 50, message = "主办学院最多 50 个字符")
    private String college;

    @Size(max = 255, message = "活动图片地址过长")
    private String image;

    @NotBlank(message = "活动地点不能为空")
    @Size(max = 100, message = "活动地点最多 100 个字符")
    private String location;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @Size(max = 2000, message = "活动简介最多 2000 个字符")
    private String description;

    @Size(max = 100, message = "主办方最多 100 个字符")
    private String organizer;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
}
