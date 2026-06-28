package com.example.device.service;

import com.example.device.entity.Device;
import com.example.device.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public List<Device> getUserDevices(Long userId) {
        return deviceRepository.findByUserId(userId);
    }

    public List<Device> getDevicesByRoom(Long userId, String room) {
        return deviceRepository.findByUserIdAndRoom(userId, room);
    }

    public List<Device> getDevicesByType(Long userId, String type) {
        return deviceRepository.findByUserIdAndType(userId, type);
    }

    public Device addDevice(String name, String type, String room, Long userId) {
        Device device = new Device(name, type, room, false, userId);
        return deviceRepository.save(device);
    }

    public Device toggleDevice(Long deviceId, Long userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        if (!device.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作该设备");
        }
        device.setStatus(!device.getStatus());
        return deviceRepository.save(device);
    }

    public Device updateDevice(Long deviceId, String name, String type, String room, Long userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        if (!device.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作该设备");
        }
        if (name != null) device.setName(name);
        if (type != null) device.setType(type);
        if (room != null) device.setRoom(room);
        return deviceRepository.save(device);
    }

    public void deleteDevice(Long deviceId, Long userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        if (!device.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作该设备");
        }
        deviceRepository.delete(device);
    }
}
