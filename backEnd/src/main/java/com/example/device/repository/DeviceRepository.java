package com.example.device.repository;

import com.example.device.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByUserId(Long userId);
    List<Device> findByUserIdAndRoom(Long userId, String room);
    List<Device> findByUserIdAndType(Long userId, String type);
}
