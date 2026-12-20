package com.voxlens.api.repository;
import com.voxlens.api.entity.TaskKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TaskKeywordRepository extends JpaRepository<TaskKeyword, Long> {
    void deleteByDeviceId(String deviceId);
}
