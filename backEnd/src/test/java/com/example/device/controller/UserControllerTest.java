package com.example.device.controller;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.device.config.JwtFilter;
import com.example.device.service.UserService;
import com.example.device.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(value = UserController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class))
@DisplayName("UserController 接口测试")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @Nested
    @DisplayName("POST /api/user/login")
    class Login {

        @Test
        @DisplayName("正向用例：正确凭证 → 返回 200 + token")
        void shouldReturnTokenOnValidCredentials() throws Exception {
            when(userService.login("zhangsan", "123456")).thenReturn("test-jwt-token");

            mockMvc.perform(post("/api/user/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("username", "zhangsan", "password", "123456"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("test-jwt-token"))
                    .andExpect(jsonPath("$.message").value("登录成功"));
        }

        @Test
        @DisplayName("异常用例：错误密码 → 返回 401")
        void shouldReturn401OnWrongPassword() throws Exception {
            when(userService.login("zhangsan", "wrong"))
                    .thenThrow(new RuntimeException("用户名或密码错误"));

            mockMvc.perform(post("/api/user/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("username", "zhangsan", "password", "wrong"))))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.error").value("用户名或密码错误"));
        }

        @Test
        @DisplayName("异常用例：空用户名 → 401")
        void shouldReturn401OnEmptyUsername() throws Exception {
            when(userService.login("", "123456"))
                    .thenThrow(new RuntimeException("用户名或密码错误"));

            mockMvc.perform(post("/api/user/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("username", "", "password", "123456"))))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("异常用例：不存在的用户 → 401")
        void shouldReturn401OnNonExistentUser() throws Exception {
            when(userService.login("nobody", "any"))
                    .thenThrow(new RuntimeException("用户名或密码错误"));

            mockMvc.perform(post("/api/user/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("username", "nobody", "password", "any"))))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.error").value("用户名或密码错误"));
        }
    }
}
