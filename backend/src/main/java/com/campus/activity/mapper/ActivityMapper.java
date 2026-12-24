package com.campus.activity.mapper;

import com.campus.activity.dto.ActivityQuery;
import com.campus.activity.entity.Activity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ActivityMapper {
    List<Activity> selectList(@Param("query") ActivityQuery query, @Param("userId") Long userId);

    Activity selectById(@Param("id") Long id, @Param("userId") Long userId);

List<Activity> selectMyActivities(@Param("userId") Long userId, @Param("status") String status);

    void insert(Activity activity);

    int update(Activity activity);

    int deleteById(@Param("id") Long id);
}
