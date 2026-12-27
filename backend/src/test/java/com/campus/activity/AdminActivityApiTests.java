package com.campus.activity;

import com.jayway.jsonpath.JsonPath;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminActivityApiTests {
    private static final String TEST_SECRET = "campus-activity-test-jwt-secret-with-at-least-32-bytes";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
    private static final String ADMIN = bearer(tokenForUser(3));
    private static final String USER = bearer(tokenForUser(1));

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRequireLoginAndAdminRole() throws Exception {
        mockMvc.perform(get("/api/admin/activities"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)));

        mockMvc.perform(get("/api/admin/activities").header("Authorization", USER))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is(403)))
                .andExpect(jsonPath("$.message", is("需要管理员权限")));

        mockMvc.perform(post("/api/admin/activities")
                        .header("Authorization", USER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(activityBody("普通用户不能发布的活动", "2099-03-01T10:00:00", "2099-03-01T12:00:00")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is(403)));
    }

    @Test
    void shouldLoginAdminAndReturnAdminRole() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"123456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.username", is("admin")))
                .andExpect(jsonPath("$.data.user.role", is("admin")))
                .andExpect(jsonPath("$.data.user.password").doesNotExist());
    }

    @Test
    void shouldListAllActivitiesForAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/activities").header("Authorization", ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.data", hasSize(4)))
                .andExpect(jsonPath("$.data[0].status", notNullValue()))
                .andExpect(jsonPath("$.data[0].joinCount", notNullValue()));
    }

    @Test
    void shouldCreateActivityAsAdmin() throws Exception {
        mockMvc.perform(post("/api/admin/activities")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(activityBody("管理员发布的新活动", "2099-03-01T10:00:00", "2099-03-01T12:00:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("活动已创建")))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.title", is("管理员发布的新活动")))
                .andExpect(jsonPath("$.data.status", is("upcoming")))
                .andExpect(jsonPath("$.data.startTime", is("2099-03-01T10:00:00")))
                .andExpect(jsonPath("$.data.endTime", is("2099-03-01T12:00:00")));

        mockMvc.perform(get("/api/admin/activities").header("Authorization", ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(5)));

        mockMvc.perform(get("/api/activities").param("keyword", "管理员发布的新活动"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].status", is("upcoming")));
    }

    @Test
    void shouldRejectInvalidActivityPayload() throws Exception {
        mockMvc.perform(post("/api/admin/activities")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(activityBody("时间颠倒的活动", "2099-03-01T12:00:00", "2099-03-01T10:00:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("结束时间必须晚于开始时间")));

        mockMvc.perform(post("/api/admin/activities")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"类别错误的活动",
                                  "category":"不存在的类别",
                                  "location":"图书馆",
                                  "startTime":"2099-03-01T10:00:00",
                                  "endTime":"2099-03-01T12:00:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("活动类别不正确")));

        mockMvc.perform(post("/api/admin/activities")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category":"学术讲座",
                                  "location":"图书馆",
                                  "startTime":"2099-03-01T10:00:00",
                                  "endTime":"2099-03-01T12:00:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("活动标题不能为空")));
    }

    @Test
    void shouldUpdateActivityIncludingDatesAndRecalculateStatus() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/admin/activities/1")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"人工智能前沿讲座（改期）",
                                  "category":"学术讲座",
                                  "college":"计算机学院",
                                  "image":"/images/activities/lecture-ai.jpg",
                                  "location":"图书馆二楼报告厅",
                                  "startTime":"2020-05-01T19:00:00",
                                  "endTime":"2020-05-01T21:00:00",
                                  "description":"管理员改期到过去，用于验证状态自动变化",
                                  "organizer":"计算机学院"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("活动已更新")))
                .andExpect(jsonPath("$.data.id", is(1)))
                .andExpect(jsonPath("$.data.title", is("人工智能前沿讲座（改期）")))
                .andExpect(jsonPath("$.data.location", is("图书馆二楼报告厅")))
                .andExpect(jsonPath("$.data.startTime", is("2020-05-01T19:00:00")))
                .andExpect(jsonPath("$.data.endTime", is("2020-05-01T21:00:00")))
                .andExpect(jsonPath("$.data.status", is("ended")))
                .andExpect(jsonPath("$.data.joinCount", is(1)));

        mockMvc.perform(get("/api/activities/1").header("Authorization", USER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title", is("人工智能前沿讲座（改期）")))
                .andExpect(jsonPath("$.data.status", is("ended")))
                .andExpect(jsonPath("$.data.joined", is(true)))
                .andExpect(jsonPath("$.data.joinCount", is(1)));

        mockMvc.perform(get("/api/users/me/notifications").header("Authorization", USER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].type", is("reschedule")))
                .andExpect(jsonPath("$.data[0].title", is("活动改期通知")))
                .andExpect(jsonPath("$.data[0].isRead", is(false)));
    }

    @Test
    void shouldAllowRescheduleAndNotifyConflictingUser() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/activities/4/join").header("Authorization", USER))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/admin/activities/1")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(activityBody("冲突改期活动", "2099-02-01T09:00:00", "2099-02-01T10:00:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("活动已更新")));

        MvcResult notifications = mockMvc.perform(get("/api/users/me/notifications").header("Authorization", USER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].type", is("reschedule_conflict")))
                .andExpect(jsonPath("$.data[0].title", is("活动时间冲突提醒")))
                .andExpect(jsonPath("$.data[0].isRead", is(false)))
                .andExpect(jsonPath("$.data[0].relatedActivityId", is(4)))
                .andExpect(jsonPath("$.data[0].content", containsString("图书馆整理志愿活动")))
                .andReturn();

        Integer notificationId = JsonPath.read(
                notifications.getResponse().getContentAsString(),
                "$.data[0].id"
        );
        mockMvc.perform(put("/api/users/me/notifications/" + notificationId + "/read")
                        .header("Authorization", USER))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/users/me/notifications/unread-count").header("Authorization", USER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is(0)));
    }

    @Test
    void shouldReturn404WhenUpdatingOrDeletingMissingActivity() throws Exception {
        mockMvc.perform(put("/api/admin/activities/999")
                        .header("Authorization", ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(activityBody("不存在的活动", "2099-03-01T10:00:00", "2099-03-01T12:00:00")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("活动不存在")));

        mockMvc.perform(delete("/api/admin/activities/999").header("Authorization", ADMIN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("活动不存在")));
    }

    @Test
    void shouldDeleteActivityAndCascadeRegistrations() throws Exception {
        mockMvc.perform(post("/api/activities/1/join").header("Authorization", USER))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/admin/activities/1").header("Authorization", ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("活动已删除")))
                .andExpect(jsonPath("$.data", is(true)));

        mockMvc.perform(get("/api/activities/1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/users/me/activities").header("Authorization", USER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    private static String activityBody(String title, String startTime, String endTime) {
        return """
                {
                  "title":"%s",
                  "category":"学术讲座",
                  "college":"计算机学院",
                  "image":"/images/activities/lecture-ai.jpg",
                  "location":"图书馆报告厅",
                  "startTime":"%s",
                  "endTime":"%s",
                  "description":"管理员测试活动",
                  "organizer":"计算机学院"
                }
                """.formatted(title, startTime, endTime);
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
