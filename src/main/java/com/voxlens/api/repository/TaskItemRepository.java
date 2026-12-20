package com.voxlens.api.repository;
import com.voxlens.api.entity.TaskItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TaskItemRepository extends JpaRepository<TaskItem, Long> {
    List<TaskItem> findByDeviceIdOrderByPinnedDescCreatedAtDesc(String deviceId);
    void deleteByDeviceId(String deviceId);
}
