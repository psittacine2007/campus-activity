package com.campus.activity.service;

import com.campus.activity.common.BusinessException;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Notification;
import com.campus.activity.mapper.NotificationMapper;
import com.campus.activity.mapper.UserActivityMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificationService {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final NotificationMapper notificationMapper;
    private final UserActivityMapper userActivityMapper;

    public NotificationService(NotificationMapper notificationMapper, UserActivityMapper userActivityMapper) {
        this.notificationMapper = notificationMapper;
        this.userActivityMapper = userActivityMapper;
    }

    public List<Notification> list(Long userId) {
        return notificationMapper.selectByUserId(userId);
    }

    public int unreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    @Transactional
    public boolean markRead(Long id, Long userId) {
        if (notificationMapper.markRead(id, userId) == 0) {
            throw BusinessException.notFound("通知不存在");
        }
        return true;
    }

    @Transactional
    public boolean markAllRead(Long userId) {
        notificationMapper.markAllRead(userId);
        return true;
    }

    /**
     * 管理员改期后，给所有已报名用户发送通知。
     * 若新时间与该用户的其他未结束活动重叠，则发送冲突通知，由用户自行决定保留哪一项。
     */
    @Transactional
    public void notifyRescheduled(Activity activity, LocalDateTime oldStart, LocalDateTime oldEnd) {
        List<Long> userIds = userActivityMapper.findUserIdsByActivityId(activity.getId());
        if (userIds.isEmpty()) {
            return;
        }
        String oldRange = formatRange(oldStart, oldEnd);
        String newRange = formatRange(activity.getStartTime(), activity.getEndTime());
        boolean checkFutureConflicts = activity.getEndTime().isAfter(LocalDateTime.now());

        for (Long userId : userIds) {
            List<Activity> conflicts = checkFutureConflicts
                    ? userActivityMapper.findConflictingActivities(userId, activity.getId())
                    : List.of();
            if (conflicts.isEmpty()) {
                insert(
                        userId,
                        "reschedule",
                        "活动改期通知",
                        "你报名的「" + activity.getTitle() + "」时间已从 " + oldRange
                                + " 调整为 " + newRange + "，请留意最新安排。",
                        activity.getId(),
                        null
                );
                continue;
            }
            for (Activity conflict : conflicts) {
                insert(
                        userId,
                        "reschedule_conflict",
                        "活动时间冲突提醒",
                        "你报名的「" + activity.getTitle() + "」时间已从 " + oldRange
                                + " 调整为 " + newRange + "，与已报名的「" + conflict.getTitle()
                                + "」时间冲突。请前往“我的活动”决定保留哪一项，并取消其中一项报名。",
                        activity.getId(),
                        conflict.getId()
                );
            }
        }
    }

    private void insert(Long userId,
                        String type,
                        String title,
                        String content,
                        Long activityId,
                        Long relatedActivityId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setActivityId(activityId);
        notification.setRelatedActivityId(relatedActivityId);
        notificationMapper.insert(notification);
    }

    private String formatRange(LocalDateTime start, LocalDateTime end) {
        return TIME_FORMAT.format(start) + " - " + TIME_FORMAT.format(end);
    }
}
