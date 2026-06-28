package com.example.device.service;

import com.example.device.entity.User;
import com.example.device.repository.UserRepository;
import com.example.device.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 单元测试")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("zhangsan", "123456", "张三", "ADMIN");
        testUser.setId(1L);
    }

    @Nested
    @DisplayName("登录功能")
    class Login {

        @Test
        @DisplayName("正确用户名密码 → 返回 token")
        void shouldReturnTokenWhenCredentialsCorrect() {
            when(userRepository.findByUsername("zhangsan")).thenReturn(Optional.of(testUser));
            when(jwtUtil.generateToken(1L, "zhangsan")).thenReturn("mocked-jwt-token");

            String token = userService.login("zhangsan", "123456");

            assertEquals("mocked-jwt-token", token);
            verify(userRepository).findByUsername("zhangsan");
            verify(jwtUtil).generateToken(1L, "zhangsan");
        }

        @Test
        @DisplayName("用户名不存在 → 抛出异常")
        void shouldThrowWhenUserNotFound() {
            when(userRepository.findByUsername("nobody")).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.login("nobody", "any"));
            assertEquals("用户名或密码错误", ex.getMessage());
            verify(jwtUtil, never()).generateToken(anyLong(), anyString());
        }

        @Test
        @DisplayName("密码错误 → 抛出异常")
        void shouldThrowWhenPasswordWrong() {
            when(userRepository.findByUsername("zhangsan")).thenReturn(Optional.of(testUser));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.login("zhangsan", "wrongpass"));
            assertEquals("用户名或密码错误", ex.getMessage());
            verify(jwtUtil, never()).generateToken(anyLong(), anyString());
        }
    }

    @Nested
    @DisplayName("获取用户信息")
    class GetUserById {

        @Test
        @DisplayName("存在的用户ID → 返回用户")
        void shouldReturnUserWhenFound() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

            User user = userService.getUserById(1L);

            assertNotNull(user);
            assertEquals("zhangsan", user.getUsername());
            assertEquals("张三", user.getNickname());
        }

        @Test
        @DisplayName("不存在的用户ID → 抛出异常")
        void shouldThrowWhenUserNotFoundById() {
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.getUserById(999L));
            assertEquals("用户不存在", ex.getMessage());
        }
    }
}
