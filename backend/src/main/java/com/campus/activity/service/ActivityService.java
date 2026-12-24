package com.campus.activity.service;

import com.campus.activity.common.BusinessException;
import com.campus.activity.dto.ActivityQuery;
import com.campus.activity.dto.ActivitySaveRequest;
import com.campus.activity.dto.ActivityResponse;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.ActivityStatus;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.UserActivityMapper;
import com.campus.activity.mapper.UserMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ActivityService {
    private static final Set<String> ALLOWED_STATUS = Set.of("upcoming", "ongoing", "ended");
    private static final Set<String> ALLOWED_SORT = Set.of("time", "hot");
    private static final Set<String> ALLOWED_CATEGORIES = Set.of("学术讲座", "文体活动", "志愿活动", "社团活动");

    private final ActivityMapper activityMapper;
    private final UserActivityMapper userActivityMapper;
    private final UserMapper userMapper;

    public ActivityService(ActivityMapper activityMapper,
                           UserActivityMapper userActivityMapper,
                           UserMapper userMapper) {
        this.activityMapper = activityMapper;
        this.userActivityMapper = userActivityMapper;
        this.userMapper = userMapper;
    }

    public List<ActivityResponse> list(ActivityQuery query, Long userId) {
        normalizeQuery(query);
        LocalDateTime now = LocalDateTime.now();
        return activityMapper.selectList(query, userId).stream()
                .map(activity -> ActivityResponse.from(activity, now))
                .toList();
    }

    public ActivityResponse detail(Long id, Long userId) {
        return ActivityResponse.from(getActivityOrThrow(id, userId), LocalDateTime.now());
    }

    public List<ActivityResponse> myActivities(Long userId, String status) {
        String normalizedStatus = normalizeStatus(status);
        LocalDateTime now = LocalDateTime.now();
        return activityMapper.selectMyActivities(userId, normalizedStatus).stream()
                .map(activity -> ActivityResponse.from(activity, now))
                .toList();
    }

    @Transactional
    public boolean join(Long activityId, Long userId) {
        if (userId == null) {
            throw BusinessException.unauthorized();
        }
        // 锁住当前用户，串行化同一用户的并发报名，避免两个时间重叠的活动同时通过校验。
        userMapper.lockById(userId.intValue());
        Activity activity = getActivityOrThrow(activityId, userId);
        ActivityStatus status = ActivityStatus.from(activity.getStartTime(), activity.getEndTime(), LocalDateTime.now());
        if (status == ActivityStatus.ENDED) {
            throw BusinessException.badRequest("活动已结束，无法报名");
        }
        if (userActivityMapper.countByUserAndActivity(userId, activityId) > 0) {
            throw BusinessException.badRequest("已报名该活动");
        }
        String conflictTitle = userActivityMapper.findConflictingActivityTitle(userId, activityId);
        if (conflictTitle != null) {
            throw BusinessException.badRequest(
                    "该活动与已报名活动「" + conflictTitle + "」时间冲突，同一时间只能参加一项活动"
            );
        }
        try {
            userActivityMapper.insert(userId, activityId);
        } catch (DuplicateKeyException exception) {
            // Service 先判断，数据库唯一约束再兜底，防止并发请求产生重复报名。
            throw BusinessException.badRequest("已报名该活动");
        }
        return true;
    }

    @Transactional
    public boolean cancel(Long activityId, Long userId) {
        getActivityOrThrow(activityId, userId);
        int affectedRows = userActivityMapper.delete(userId, activityId);
        if (affectedRows == 0) {
            throw BusinessException.badRequest("未报名该活动");
        }
        return true;
    }

public List<ActivityResponse> adminList() {
        ActivityQuery query = new ActivityQuery();
        normalizeQuery(query);
        LocalDateTime now = LocalDateTime.now();
        return activityMapper.selectList(query, null).stream()
                .map(activity -> ActivityResponse.from(activity, now))
                .toList();
    }

    @Transactional
    public ActivityResponse create(ActivitySaveRequest req) {
        validateSaveRequest(req);
        Activity activity = new Activity();
        applySaveRequest(activity, req);
        activityMapper.insert(activity);
        return ActivityResponse.from(activityMapper.selectById(activity.getId(), null), LocalDateTime.now());
    }

    @Transactional
    public ActivityResponse update(Long id, ActivitySaveRequest req) {
        validateSaveRequest(req);
        Activity activity = getActivityOrThrow(id, null);
        applySaveRequest(activity, req);
        activityMapper.update(activity);
        return ActivityResponse.from(activityMapper.selectById(id, null), LocalDateTime.now());
    }

    @Transactional
    public boolean delete(Long id) {
        getActivityOrThrow(id, null);
        activityMapper.deleteById(id);
        return true;
    }

    private void validateSaveRequest(ActivitySaveRequest req) {
        String category = trimToNull(req.getCategory());
        if (!ALLOWED_CATEGORIES.contains(category)) {
            throw BusinessException.badRequest("活动类别不正确");
        }
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw BusinessException.badRequest("结束时间必须晚于开始时间");
        }
    }

    private void applySaveRequest(Activity activity, ActivitySaveRequest req) {
        activity.setTitle(req.getTitle().trim());
        activity.setCategory(req.getCategory().trim());
        activity.setCollege(trimToNull(req.getCollege()));
        activity.setImage(trimToNull(req.getImage()));
        activity.setLocation(req.getLocation().trim());
        activity.setStartTime(req.getStartTime());
        activity.setEndTime(req.getEndTime());
        activity.setDescription(trimToNull(req.getDescription()));
        activity.setOrganizer(trimToNull(req.getOrganizer()));
    }

    private Activity getActivityOrThrow(Long id, Long userId) {
        Activity activity = activityMapper.selectById(id, userId);
        if (activity == null) {
            throw BusinessException.notFound("活动不存在");
        }
        return activity;
    }

    private void normalizeQuery(ActivityQuery query) {
        query.setKeyword(trimToNull(query.getKeyword()));
        query.setCategory(trimToNull(query.getCategory()));
        query.setCollege(trimToNull(query.getCollege()));
        query.setStatus(normalizeStatus(query.getStatus()));
        String sort = trimToNull(query.getSort());
        query.setSort(sort == null ? "time" : sort);
        if (!ALLOWED_SORT.contains(query.getSort())) {
            throw BusinessException.badRequest("不支持的排序方式");
        }
    }

    private String normalizeStatus(String status) {
        String value = trimToNull(status);
        if (value != null && !ALLOWED_STATUS.contains(value)) {
            throw BusinessException.badRequest("不支持的活动状态");
        }
        return value;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
