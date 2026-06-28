package com.example.device.service;

import com.example.device.entity.Device;
import com.example.device.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeviceService 单元测试")
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private DeviceService deviceService;

    private Device lightDevice;
    private Device acDevice;
    private final Long userId = 1L;

    @BeforeEach
    void setUp() {
        lightDevice = new Device("客厅顶灯", "LIGHT", "客厅", true, userId);
        lightDevice.setId(1L);
        acDevice = new Device("客厅空调", "AC", "客厅", false, userId);
        acDevice.setId(2L);
    }

    @Nested
    @DisplayName("获取设备列表")
    class GetDevices {

        @Test
        @DisplayName("获取用户所有设备")
        void shouldReturnAllUserDevices() {
            when(deviceRepository.findByUserId(userId))
                    .thenReturn(Arrays.asList(lightDevice, acDevice));

            List<Device> devices = deviceService.getUserDevices(userId);

            assertEquals(2, devices.size());
            assertEquals("客厅顶灯", devices.get(0).getName());
        }

        @Test
        @DisplayName("按房间筛选设备")
        void shouldFilterByRoom() {
            when(deviceRepository.findByUserIdAndRoom(userId, "客厅"))
                    .thenReturn(Arrays.asList(lightDevice, acDevice));

            List<Device> devices = deviceService.getDevicesByRoom(userId, "客厅");

            assertEquals(2, devices.size());
            devices.forEach(d -> assertEquals("客厅", d.getRoom()));
        }

        @Test
        @DisplayName("按类型筛选设备")
        void shouldFilterByType() {
            when(deviceRepository.findByUserIdAndType(userId, "LIGHT"))
                    .thenReturn(List.of(lightDevice));

            List<Device> devices = deviceService.getDevicesByType(userId, "LIGHT");

            assertEquals(1, devices.size());
            assertEquals("LIGHT", devices.get(0).getType());
        }
    }

    @Nested
    @DisplayName("添加设备")
    class AddDevice {

        @Test
        @DisplayName("正常添加设备 → 默认关闭状态")
        void shouldAddDeviceWithDefaultOffStatus() {
            Device savedDevice = new Device("新风扇", "FAN", "阳台", false, userId);
            savedDevice.setId(3L);
            when(deviceRepository.save(any(Device.class))).thenReturn(savedDevice);

            Device result = deviceService.addDevice("新风扇", "FAN", "阳台", userId);

            assertNotNull(result);
            assertEquals("新风扇", result.getName());
            assertEquals("FAN", result.getType());
            assertEquals("阳台", result.getRoom());
            assertFalse(result.getStatus());

            ArgumentCaptor<Device> captor = ArgumentCaptor.forClass(Device.class);
            verify(deviceRepository).save(captor.capture());
            assertEquals(userId, captor.getValue().getUserId());
            assertFalse(captor.getValue().getStatus());
        }
    }

    @Nested
    @DisplayName("设备开关")
    class ToggleDevice {

        @Test
        @DisplayName("关闭 → 开启")
        void shouldTurnOnWhenOff() {
            when(deviceRepository.findById(2L)).thenReturn(Optional.of(acDevice));
            when(deviceRepository.save(any(Device.class))).thenAnswer(inv -> inv.getArgument(0));

            Device result = deviceService.toggleDevice(2L, userId);

            assertTrue(result.getStatus());
        }

        @Test
        @DisplayName("开启 → 关闭")
        void shouldTurnOffWhenOn() {
            when(deviceRepository.findById(1L)).thenReturn(Optional.of(lightDevice));
            when(deviceRepository.save(any(Device.class))).thenAnswer(inv -> inv.getArgument(0));

            Device result = deviceService.toggleDevice(1L, userId);

            assertFalse(result.getStatus());
        }

        @Test
        @DisplayName("设备不存在 → 抛出异常")
        void shouldThrowWhenDeviceNotFound() {
            when(deviceRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> deviceService.toggleDevice(999L, userId));
            assertEquals("设备不存在", ex.getMessage());
        }

        @Test
        @DisplayName("无权限操作他人设备 → 抛出异常")
        void shouldThrowWhenNotOwner() {
            when(deviceRepository.findById(1L)).thenReturn(Optional.of(lightDevice));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> deviceService.toggleDevice(1L, 999L));
            assertEquals("无权限操作该设备", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("更新设备")
    class UpdateDevice {

        @Test
        @DisplayName("更新设备名称和房间")
        void shouldUpdateNameAndRoom() {
            when(deviceRepository.findById(1L)).thenReturn(Optional.of(lightDevice));
            when(deviceRepository.save(any(Device.class))).thenAnswer(inv -> inv.getArgument(0));

            Device result = deviceService.updateDevice(1L, "主卧顶灯", null, "主卧", userId);

            assertEquals("主卧顶灯", result.getName());
            assertEquals("主卧", result.getRoom());
            assertEquals("LIGHT", result.getType());
        }

        @Test
        @DisplayName("更新不存在的设备 → 抛出异常")
        void shouldThrowWhenDeviceNotFoundOnUpdate() {
            when(deviceRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> deviceService.updateDevice(999L, "x", "y", "z", userId));
            assertEquals("设备不存在", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("删除设备")
    class DeleteDevice {

        @Test
        @DisplayName("正常删除设备")
        void shouldDeleteDevice() {
            when(deviceRepository.findById(1L)).thenReturn(Optional.of(lightDevice));
            doNothing().when(deviceRepository).delete(lightDevice);

            assertDoesNotThrow(() -> deviceService.deleteDevice(1L, userId));
            verify(deviceRepository).delete(lightDevice);
        }

        @Test
        @DisplayName("删除他人设备 → 抛出异常")
        void shouldThrowWhenDeleteOthersDevice() {
            when(deviceRepository.findById(1L)).thenReturn(Optional.of(lightDevice));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> deviceService.deleteDevice(1L, 999L));
            assertEquals("无权限操作该设备", ex.getMessage());
            verify(deviceRepository, never()).delete(any());
        }
    }
}
