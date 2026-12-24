package com.campus.activity.service;

import com.campus.activity.common.BusinessException;
import com.campus.activity.dto.LoginRequest;
import com.campus.activity.dto.RegisterRequest;
import com.campus.activity.dto.UserUpdateRequest;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final String ROLE_ADMIN = "admin";

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User getById(int id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    public User register(RegisterRequest req) {
        if (userMapper.findByUsername(req.getUsername()) != null) {
            throw BusinessException.badRequest("用户名已存在");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole("user");
        user.setNickname(req.getNickname() == null ? req.getUsername() : req.getNickname());
        user.setCollege(req.getCollege());
        user.setEmail(normalize(req.getEmail()));
        user.setPhone(normalize(req.getPhone()));
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    public User login(LoginRequest req) {
        User user = userMapper.findByUsername(req.getUsername());
        // 用户不存在与密码错误统一提示，避免被枚举用户名
        if (user == null || !encoder.matches(req.getPassword(), user.getPassword())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }
        user.setPassword(null);
        return user;
    }

    public User updateProfile(int userId, UserUpdateRequest req) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        // 传 null 表示不修改；传空字符串表示清空该字段
        if (req.getNickname() != null) user.setNickname(normalize(req.getNickname()));
        if (req.getCollege() != null) user.setCollege(normalize(req.getCollege()));
        if (req.getEmail() != null) user.setEmail(normalize(req.getEmail()));
        if (req.getPhone() != null) user.setPhone(normalize(req.getPhone()));
        if (req.getBio() != null) user.setBio(normalize(req.getBio()));
        if (req.getAvatar() != null) user.setAvatar(normalize(req.getAvatar()));

        userMapper.updateProfile(user);

        user.setPassword(null);
        return user;
    }
/** 管理员接口的统一权限校验：未登录 401，普通用户 403。 */
    public User requireAdmin(Long userId) {
        if (userId == null) {
            throw BusinessException.unauthorized();
        }
        User user = userMapper.findById(userId.intValue());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (!ROLE_ADMIN.equals(user.getRole())) {
            throw BusinessException.forbidden("需要管理员权限");
        }
        return user;
    }

    /** 去空格，空字符串转 null，便于前端用空串清空字段 */
    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
