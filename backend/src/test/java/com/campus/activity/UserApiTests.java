package com.campus.activity;

import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserApiTests {
    private static final String TEST_SECRET = "campus-activity-test-jwt-secret-with-at-least-32-bytes";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @Test
    void shouldPersistRegistrationProfileFields() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("newuser", "newuser@example.com", "13900139000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.data.username", is("newuser")))
                .andExpect(jsonPath("$.data.email", is("newuser@example.com")))
                .andExpect(jsonPath("$.data.phone", is("13900139000")))
                .andExpect(jsonPath("$.data.password").doesNotExist());

        User saved = userMapper.findByUsername("newuser");
        assertNotNull(saved);
        assertEquals("newuser@example.com", saved.getEmail());
        assertEquals("13900139000", saved.getPhone());
        assertNotEquals("123456", saved.getPassword());
        assertTrue(saved.getPassword().startsWith("$2"));
    }

    @Test
    void shouldRegisterWithOnlyRequiredFields() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"minimal","password":"123456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("minimal")))
                .andExpect(jsonPath("$.data.nickname", is("minimal")))
                .andExpect(jsonPath("$.data.email").doesNotExist())
                .andExpect(jsonPath("$.data.phone").doesNotExist());

        User saved = userMapper.findByUsername("minimal");
        assertNotNull(saved);
        assertNull(saved.getEmail());
        assertNull(saved.getPhone());
    }

    @Test
    void shouldLoginAfterRegistrationAndRejectWrongPassword() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("loginuser", "loginuser@example.com", "13900139111")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"loginuser","password":"123456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.user.username", is("loginuser")));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"loginuser","password":"wrong-password"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("用户名或密码错误")));
    }

    @Test
    void shouldRejectDuplicateUsername() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("duplicate", "dup1@example.com", "13900139222")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("duplicate", "dup2@example.com", "13900139223")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("用户名已存在")));
    }

    @Test
    void shouldRejectInvalidRegistrationEmailAndPhone() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("badmail", "not-an-email", "13900139333")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("邮箱格式不正确")));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("badphone", "badphone@example.com", "12345")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("手机号格式不正确")));
    }

    @Test
    void shouldUpdateAndReadBackProfile() throws Exception {
        mockMvc.perform(put("/api/users/me")
                        .header("Authorization", bearerForUser(1))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname":"汤姆猫",
                                  "email":"new-tom@example.com",
                                  "phone":"13800138111",
                                  "bio":"更新后的简介",
                                  "avatar":"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname", is("汤姆猫")))
                .andExpect(jsonPath("$.data.avatar", is("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==")));

        mockMvc.perform(get("/api/users/me").header("Authorization", bearerForUser(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email", is("new-tom@example.com")))
                .andExpect(jsonPath("$.data.phone", is("13800138111")))
                .andExpect(jsonPath("$.data.bio", is("更新后的简介")));
    }

    @Test
    void shouldRequireLoginForProfile() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)));
    }

    private static String registerBody(String username, String email, String phone) {
        return """
                {
                  "username":"%s",
                  "password":"123456",
                  "nickname":"测试用户",
                  "college":"软件学院",
                  "email":"%s",
                  "phone":"%s"
                }
                """.formatted(username, email, phone);
    }

    private static String bearerForUser(long userId) {
        Instant now = Instant.now();
        String token = Jwts.builder()
                .claim("userId", userId)
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(7, ChronoUnit.DAYS)))
                .signWith(KEY)
                .compact();
        return "Bearer " + token;
    }
}
