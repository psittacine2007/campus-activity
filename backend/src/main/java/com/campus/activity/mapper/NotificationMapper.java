package com.campus.activity.mapper;

import com.campus.activity.entity.Notification;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("""
            INSERT INTO notifications(user_id, type, title, content, activity_id, related_activity_id)
            VALUES(#{userId}, #{type}, #{title}, #{content}, #{activityId}, #{relatedActivityId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Select("""
            SELECT *
            FROM notifications
            WHERE user_id = #{userId}
            ORDER BY is_read ASC, created_at DESC, id DESC
            """)
    List<Notification> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM notifications WHERE user_id = #{userId} AND is_read = FALSE")
    int countUnread(@Param("userId") Long userId);

    @Update("UPDATE notifications SET is_read = TRUE WHERE id = #{id} AND user_id = #{userId}")
    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notifications SET is_read = TRUE WHERE user_id = #{userId} AND is_read = FALSE")
    int markAllRead(@Param("userId") Long userId);
}
