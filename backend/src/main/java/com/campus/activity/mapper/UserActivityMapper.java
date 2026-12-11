package com.campus.activity.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserActivityMapper {

    @Select("SELECT COUNT(*) FROM user_activity WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int countByUserAndActivity(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Insert("INSERT INTO user_activity(user_id, activity_id, created_at) VALUES(#{userId}, #{activityId}, NOW())")
    int insert(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Delete("DELETE FROM user_activity WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int delete(@Param("userId") Long userId, @Param("activityId") Long activityId);
}
