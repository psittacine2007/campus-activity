package com.campus.activity.auth;

import com.campus.activity.common.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * 从成员乙签发的 JWT 中解析当前用户 ID。
 * 活动接口不接收前端传入的 userId，也不在服务端保存 token。
 */
@Service
public class JwtCurrentUserService implements CurrentUserService {
    private static final String BEARER_PREFIX = "Bearer ";

    private final SecretKey secretKey;

    public JwtCurrentUserService(@Value("${app.jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Long resolveUserId(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }
        if (!authorizationHeader.startsWith(BEARER_PREFIX)) {
            throw BusinessException.unauthorized();
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw BusinessException.unauthorized();
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long userId = extractUserId(claims);
            if (userId == null || userId <= 0) {
                throw BusinessException.unauthorized();
            }
            return userId;
        } catch (JwtException | IllegalArgumentException exception) {
            // 签名错误、token 过期、结构错误都按统一契约返回 401，不泄露具体原因。
            throw BusinessException.unauthorized();
        }
    }

    private Long extractUserId(Claims claims) {
        // 优先读取成员乙常用的 userId；同时兼容 sub/id，降低双方联调时的字段耦合。
        for (String claimName : new String[]{"userId", "id", "uid"}) {
            Long value = toPositiveLong(claims.get(claimName));
            if (value != null) {
                return value;
            }
        }
        return toPositiveLong(claims.getSubject());
    }

    private Long toPositiveLong(Object value) {
        if (value instanceof Number number) {
            long result = number.longValue();
            return result > 0 ? result : null;
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                long result = Long.parseLong(text.trim());
                return result > 0 ? result : null;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
