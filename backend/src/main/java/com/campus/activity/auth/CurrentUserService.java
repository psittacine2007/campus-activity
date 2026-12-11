package com.campus.activity.auth;

/**
 * 活动模块只依赖“当前用户 ID”，用户 ID 必须由服务端从 JWT 解析。
 */
public interface CurrentUserService {
    Long resolveUserId(String authorizationHeader);
}
