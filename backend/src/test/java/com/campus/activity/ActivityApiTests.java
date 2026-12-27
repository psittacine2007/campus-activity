package com.campus.activity;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import com.campus.activity.mapper.UserActivityMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ActivityApiTests {
    private static final String TEST_SECRET = "campus-activity-test-jwt-secret-with-at-least-32-bytes";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
    private static final String USER_ONE = bearer(tokenForUser(1));
    private static final String USER_TWO = bearer(tokenForUser(2));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserActivityMapper userActivityMapper;

    @Test
    void shouldListAndFilterActivitiesWithLowercaseStatus() throws Exception {
        mockMvc.perform(get("/api/activities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("ok")))
                .andExpect(jsonPath("$.data", hasSize(4)))
                .andExpect(jsonPath("$.data[0].joinCount", is(0)));

        mockMvc.perform(get("/api/activities").param("keyword", "人工智能"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].status", is("upcoming")));

        mockMvc.perform(get("/api/activities").param("category", "志愿活动"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        mockMvc.perform(get("/api/activities").param("status", "ended"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id", is(3)));
    }

    @Test
    void shouldReturnIso8601Time() throws Exception {
        mockMvc.perform(get("/api/activities/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.startTime", is("2099-01-01T19:00:00")))
                .andExpect(jsonPath("$.data.endTime", is("2099-01-01T21:00:00")));
    }

    @Test
    void shouldSortByJoinCountWhenSortIsHot() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_TWO))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/activities/4/join").header("Authorization", USER_TWO))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/activities").param("sort", "hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id", is(1)))
                .andExpect(jsonPath("$.data[0].joinCount", is(2)))
                .andExpect(jsonPath("$.data[1].id", is(4)))
                .andExpect(jsonPath("$.data[1].joinCount", is(1)));
    }

    @Test
    void shouldReturn404WhenActivityDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/activities/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is(404)))
                .andExpect(jsonPath("$.message", is("活动不存在")));
    }

    @Test
    void shouldRejectJoinWithoutLogin() throws Exception {
        mockMvc.perform(post("/api/activities/1/join"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)))
                .andExpect(jsonPath("$.message", is("未登录")))
                .andExpect(jsonPath("$.data", nullValue()));
    }

    @Test
    void shouldRejectInvalidAndExpiredTokens() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", is("未登录")));

        String expiredToken = Jwts.builder()
                .claim("userId", 1)
                .expiration(Date.from(Instant.now().minus(1, ChronoUnit.DAYS)))
                .signWith(KEY)
                .compact();
        mockMvc.perform(get("/api/users/me/activities").header("Authorization", bearer(expiredToken)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)));
    }

    @Test
    void shouldJoinAndRefreshJoinedStateAndJoinCount() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("报名成功")))
                .andExpect(jsonPath("$.data", is(true)));

        mockMvc.perform(get("/api/activities/1").header("Authorization", USER_ONE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.joined", is(true)))
                .andExpect(jsonPath("$.data.joinCount", is(1)));

        mockMvc.perform(get("/api/users/me/activities").header("Authorization", USER_ONE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id", is(1)))
                .andExpect(jsonPath("$.data[0].joinedAt", notNullValue()));
    }

    @Test
    void shouldRejectDuplicateJoinWith400() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)))
                .andExpect(jsonPath("$.message", is("已报名该活动")));
    }

    @Test
    void shouldRejectJoinWhenTimeConflictsWithExistingRegistration() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/activities/2/join").header("Authorization", USER_ONE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)))
                .andExpect(jsonPath("$.message", is(
                        "该活动与已报名活动「人工智能前沿讲座」时间冲突，同一时间只能参加一项活动"
                )));

        // 不同用户不受影响，USER_TWO 可以正常报名活动 2。
        mockMvc.perform(post("/api/activities/2/join").header("Authorization", USER_TWO))
                .andExpect(status().isOk());
    }

    @Test
    void shouldIgnoreEndedActivitiesWhenCheckingJoinConflict() throws Exception {
        // 直接插入一条已结束活动的报名记录，模拟历史行程。
        userActivityMapper.insert(1L, 3L);

        // 活动 3 已结束但时间上覆盖活动 2；历史活动不应阻止当前/未来报名。
        mockMvc.perform(post("/api/activities/2/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)));
    }

    @Test
    void shouldCancelJoinAndRejectSecondCancel() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("已取消报名")))
                .andExpect(jsonPath("$.data", is(true)));

        mockMvc.perform(delete("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("未报名该活动")));
    }

    @Test
    void shouldRejectJoinForEndedActivity() throws Exception {
        mockMvc.perform(post("/api/activities/3/join").header("Authorization", USER_ONE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)))
                .andExpect(jsonPath("$.message", is("活动已结束，无法报名")));
    }

    @Test
    void shouldKeepDifferentUsersDataIsolated() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER_ONE))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/me/activities").header("Authorization", USER_TWO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        mockMvc.perform(get("/api/activities/1").header("Authorization", USER_TWO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.joined", is(false)))
                .andExpect(jsonPath("$.data.joinCount", is(1)));
    }

    @Test
    void shouldAcceptNumericSubjectAsUserIdFallback() throws Exception {
        String subjectOnlyToken = Jwts.builder()
                .subject("1")
                .expiration(Date.from(Instant.now().plus(7, ChronoUnit.DAYS)))
                .signWith(KEY)
                .compact();
        mockMvc.perform(post("/api/activities/4/join").header("Authorization", bearer(subjectOnlyToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is(true)));
    }

    @Test
    void shouldRejectUnsupportedStatusAndSort() throws Exception {
        mockMvc.perform(get("/api/activities").param("status", "UPCOMING"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));

        mockMvc.perform(get("/api/activities").param("sort", "startTime"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("不支持的排序方式")));
    }

    private static String tokenForUser(long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .claim("userId", userId)
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(7, ChronoUnit.DAYS)))
                .signWith(KEY)
                .compact();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
