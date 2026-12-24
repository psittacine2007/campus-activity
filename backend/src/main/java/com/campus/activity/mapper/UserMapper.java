package com.campus.activity.mapper;

import com.campus.activity.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(@Param("id") int id);

    @Select("SELECT id FROM users WHERE id = #{id} FOR UPDATE")
    Long lockById(@Param("id") int id);

    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    @Insert("INSERT INTO users(username, password, role, nickname, college, email, phone) " +
            "VALUES(#{username}, #{password}, #{role}, #{nickname}, #{college}, #{email}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE users SET nickname=#{nickname}, college=#{college}, " +
            "email=#{email}, phone=#{phone}, bio=#{bio}, avatar=#{avatar} " +
            "WHERE id=#{id}")
    int updateProfile(User user);
}
