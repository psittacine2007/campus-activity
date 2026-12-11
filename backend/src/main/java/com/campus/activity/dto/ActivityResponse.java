package com.campus.activity.dto;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.ActivityStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

public class ActivityResponse {
    private Long id;
    private String title;
    private String category;
    private String college;
    private String image;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private String organizer;
    private String status;
    private boolean joined;
    private int joinCount;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime joinedAt;

    public static ActivityResponse from(Activity activity, LocalDateTime now) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setTitle(activity.getTitle());
        response.setCategory(activity.getCategory());
        response.setCollege(activity.getCollege());
        response.setImage(activity.getImage());
        response.setLocation(activity.getLocation());
        response.setStartTime(activity.getStartTime());
        response.setEndTime(activity.getEndTime());
        response.setDescription(activity.getDescription());
        response.setOrganizer(activity.getOrganizer());
        response.setStatus(ActivityStatus.from(activity.getStartTime(), activity.getEndTime(), now).getCode());
        response.setJoined(Boolean.TRUE.equals(activity.getJoined()));
        response.setJoinCount(activity.getJoinCount() == null ? 0 : activity.getJoinCount());
        response.setJoinedAt(activity.getJoinedAt());
        return response;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isJoined() { return joined; }
    public void setJoined(boolean joined) { this.joined = joined; }
    public int getJoinCount() { return joinCount; }
    public void setJoinCount(int joinCount) { this.joinCount = joinCount; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
}
