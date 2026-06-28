package com.example.device.controller;

import com.example.device.dto.DeviceRequest;
import com.example.device.entity.Device;
import com.example.device.service.DeviceService;
import com.example.device.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/device")
public class DeviceController {

    private final DeviceService deviceService;
    private final JwtUtil jwtUtil;

    public DeviceController(DeviceService deviceService, JwtUtil jwtUtil) {
        this.deviceService = deviceService;
        this.jwtUtil = jwtUtil;
    }

    private Long extractUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        return jwtUtil.parseToken(token).get("userId", Long.class);
    }

    @GetMapping("/list")
    public ResponseEntity<List<Device>> listDevices(HttpServletRequest request) {
        Long userId = extractUserId(request);
        return ResponseEntity.ok(deviceService.getUserDevices(userId));
    }

    @GetMapping("/room/{room}")
    public ResponseEntity<List<Device>> listByRoom(@PathVariable String room, HttpServletRequest request) {
        Long userId = extractUserId(request);
        return ResponseEntity.ok(deviceService.getDevicesByRoom(userId, room));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Device>> listByType(@PathVariable String type, HttpServletRequest request) {
        Long userId = extractUserId(request);
        return ResponseEntity.ok(deviceService.getDevicesByType(userId, type));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addDevice(@RequestBody DeviceRequest deviceRequest, HttpServletRequest request) {
        try {
            Long userId = extractUserId(request);
            Device device = deviceService.addDevice(
                    deviceRequest.getName(),
                    deviceRequest.getType(),
                    deviceRequest.getRoom(),
                    userId);
            return ResponseEntity.ok(Map.of("message", "设备添加成功", "device", device));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/toggle/{id}")
    public ResponseEntity<?> toggleDevice(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = extractUserId(request);
            Device device = deviceService.toggleDevice(id, userId);
            return ResponseEntity.ok(Map.of(
                    "message", device.getStatus() ? "设备已开启" : "设备已关闭",
                    "device", device));
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateDevice(@PathVariable Long id,
                                          @RequestBody DeviceRequest deviceRequest,
                                          HttpServletRequest request) {
        try {
            Long userId = extractUserId(request);
            Device device = deviceService.updateDevice(
                    id,
                    deviceRequest.getName(),
                    deviceRequest.getType(),
                    deviceRequest.getRoom(),
                    userId);
            return ResponseEntity.ok(Map.of("message", "设备更新成功", "device", device));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteDevice(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = extractUserId(request);
            deviceService.deleteDevice(id, userId);
            return ResponseEntity.ok(Map.of("message", "设备删除成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
