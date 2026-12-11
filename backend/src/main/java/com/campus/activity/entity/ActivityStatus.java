package com.campus.activity.entity;

import java.time.LocalDateTime;

public enum ActivityStatus {
    UPCOMING("upcoming"),
    ONGOING("ongoing"),
    ENDED("ended");

    private final String code;

    ActivityStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ActivityStatus from(LocalDateTime startTime, LocalDateTime endTime, LocalDateTime now) {
        if (now.isBefore(startTime)) {
            return UPCOMING;
        }
        if (!now.isBefore(endTime)) {
            return ENDED;
        }
        return ONGOING;
    }
}
