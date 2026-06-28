package com.example.device.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.device.config.JwtFilter;
import com.example.device.entity.Device;
import com.example.device.service.DeviceService;
import com.example.device.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;

@WebMvcTest(value = DeviceController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class))
@DisplayName("DeviceController 接口测试")
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DeviceService deviceService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private Claims claims;

    private final String authHeader = "Bearer test-token";
    private Device lightDevice;
    private Device acDevice;
    private Device newDevice;

    @BeforeEach
    void setUp() {
        lightDevice = new Device("客厅顶灯", "LIGHT", "客厅", true, 1L);
        lightDevice.setId(1L);
        acDevice = new Device("客厅空调", "AC", "客厅", false, 1L);
        acDevice.setId(2L);
        newDevice = new Device("新风扇", "FAN", "阳台", false, 1L);
        newDevice.setId(3L);

        when(jwtUtil.parseToken("test-token")).thenReturn(claims);
        when(claims.get("userId", Long.class)).thenReturn(1L);
    }

    @Nested
    @DisplayName("GET /api/device/list")
    class ListDevices {

        @Test
        @DisplayName("正向用例：获取用户设备列表 → 200")
        void shouldReturnDeviceList() throws Exception {
            List<Device> devices = Arrays.asList(lightDevice, acDevice);
            when(deviceService.getUserDevices(1L)).thenReturn(devices);

            mockMvc.perform(get("/api/device/list")
                            .header("Authorization", authHeader))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].name").value("客厅顶灯"))
                    .andExpect(jsonPath("$[1].name").value("客厅空调"));
        }

    }

    @Nested
    @DisplayName("GET /api/device/room/{room}")
    class ListByRoom {

        @Test
        @DisplayName("正向用例：按房间筛选 → 200")
        void shouldFilterByRoom() throws Exception {
            when(deviceService.getDevicesByRoom(1L, "客厅"))
                    .thenReturn(Arrays.asList(lightDevice, acDevice));

            mockMvc.perform(get("/api/device/room/客厅")
                            .header("Authorization", authHeader))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }

    @Nested
    @DisplayName("GET /api/device/type/{type}")
    class ListByType {

        @Test
        @DisplayName("正向用例：按类型筛选 → 200")
        void shouldFilterByType() throws Exception {
            when(deviceService.getDevicesByType(1L, "LIGHT"))
                    .thenReturn(List.of(lightDevice));

            mockMvc.perform(get("/api/device/type/LIGHT")
                            .header("Authorization", authHeader))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].type").value("LIGHT"));
        }
    }

    @Nested
    @DisplayName("POST /api/device/add")
    class AddDevice {

        @Test
        @DisplayName("正向用例：添加设备 → 200 + 返回设备信息")
        void shouldAddDevice() throws Exception {
            when(deviceService.addDevice("新风扇", "FAN", "阳台", 1L))
                    .thenReturn(newDevice);

            mockMvc.perform(post("/api/device/add")
                            .header("Authorization", authHeader)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("name", "新风扇", "type", "FAN", "room", "阳台"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("设备添加成功"))
                    .andExpect(jsonPath("$.device.name").value("新风扇"))
                    .andExpect(jsonPath("$.device.status").value(false));
        }

        @Test
        @DisplayName("异常用例：添加设备缺少名称 → 由 Controller 转发到 Service（null 值）")
        void shouldHandleNullName() throws Exception {
            when(deviceService.addDevice(null, "FAN", "阳台", 1L))
                    .thenReturn(newDevice);

            mockMvc.perform(post("/api/device/add")
                            .header("Authorization", authHeader)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("type", "FAN", "room", "阳台"))))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("POST /api/device/toggle/{id}")
    class ToggleDevice {

        @Test
        @DisplayName("正向用例：关闭设备 → 开启 → 200")
        void shouldToggleOn() throws Exception {
            Device toggled = new Device("客厅空调", "AC", "客厅", true, 1L);
            toggled.setId(2L);
            when(deviceService.toggleDevice(2L, 1L)).thenReturn(toggled);

            mockMvc.perform(post("/api/device/toggle/2")
                            .header("Authorization", authHeader))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("设备已开启"))
                    .andExpect(jsonPath("$.device.status").value(true));
        }

        @Test
        @DisplayName("正向用例：开启设备 → 关闭 → 200")
        void shouldToggleOff() throws Exception {
            Device toggled = new Device("客厅顶灯", "LIGHT", "客厅", false, 1L);
            toggled.setId(1L);
            when(deviceService.toggleDevice(1L, 1L)).thenReturn(toggled);

            mockMvc.perform(post("/api/device/toggle/1")
                            .header("Authorization", authHeader))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("设备已关闭"));
        }

        @Test
        @DisplayName("异常用例：切换不存在的设备 → 400")
        void shouldReturn400OnToggleNonExistent() throws Exception {
            when(deviceService.toggleDevice(999L, 1L))
                    .thenThrow(new RuntimeException("设备不存在"));

            mockMvc.perform(post("/api/device/toggle/999")
                            .header("Authorization", authHeader))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("设备不存在"));
        }
    }

    @Nested
    @DisplayName("PUT /api/device/update/{id}")
    class UpdateDevice {

        @Test
        @DisplayName("正向用例：更新设备名称 → 200")
        void shouldUpdateDevice() throws Exception {
            Device updated = new Device("主卧顶灯", "LIGHT", "主卧", true, 1L);
            updated.setId(1L);
            when(deviceService.updateDevice(eq(1L), eq("主卧顶灯"), eq("LIGHT"), eq("主卧"), eq(1L)))
                    .thenReturn(updated);

            mockMvc.perform(put("/api/device/update/1")
                            .header("Authorization", authHeader)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("name", "主卧顶灯", "type", "LIGHT", "room", "主卧"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("设备更新成功"))
                    .andExpect(jsonPath("$.device.name").value("主卧顶灯"));
        }

        @Test
        @DisplayName("异常用例：更新不存在的设备 → 400")
        void shouldReturn400OnUpdateNonExistent() throws Exception {
            when(deviceService.updateDevice(eq(999L), any(), any(), any(), eq(1L)))
                    .thenThrow(new RuntimeException("设备不存在"));

            mockMvc.perform(put("/api/device/update/999")
                            .header("Authorization", authHeader)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("name", "x", "type", "LIGHT", "room", "客厅"))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("设备不存在"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/device/delete/{id}")
    class DeleteDevice {

        @Test
        @DisplayName("正向用例：删除设备 → 200")
        void shouldDeleteDevice() throws Exception {
            doNothing().when(deviceService).deleteDevice(1L, 1L);

            mockMvc.perform(delete("/api/device/delete/1")
                            .header("Authorization", authHeader))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("设备删除成功"));
        }

        @Test
        @DisplayName("异常用例：删除他人设备 → 400")
        void shouldReturn400OnDeleteOthersDevice() throws Exception {
            doThrow(new RuntimeException("无权限操作该设备"))
                    .when(deviceService).deleteDevice(1L, 1L);

            mockMvc.perform(delete("/api/device/delete/1")
                            .header("Authorization", authHeader))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("无权限操作该设备"));
        }
    }
}
