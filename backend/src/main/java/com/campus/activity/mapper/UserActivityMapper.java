package com.campus.activity.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserActivityMapper {

    @Select("SELECT COUNT(*) FROM user_activity WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int countByUserAndActivity(@Param("userId") Long userId, @Param("activityId") Long activityId);

    /**
     * 查询当前用户已报名的其他活动中，与指定活动时间区间重叠的第一场活动标题。
     * 区间重叠判断：other.start < current.end AND other.end > current.start。
     */
    @Select("""
            SELECT a.title
            FROM user_activity ua
            JOIN activities a ON a.id = ua.activity_id
            JOIN activities c ON c.id = #{activityId}
            WHERE ua.user_id = #{userId}
              AND ua.activity_id <> #{activityId}
              AND a.start_time < c.end_time
              AND a.end_time > c.start_time
            ORDER BY a.start_time
            LIMIT 1
            """)
    String findConflictingActivityTitle(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Insert("INSERT INTO user_activity(user_id, activity_id, created_at) VALUES(#{userId}, #{activityId}, NOW())")
    int insert(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Delete("DELETE FROM user_activity WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int delete(@Param("userId") Long userId, @Param("activityId") Long activityId);
}
