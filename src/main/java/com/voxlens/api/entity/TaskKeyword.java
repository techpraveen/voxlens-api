package com.voxlens.api.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "task_keywords")
public class TaskKeyword {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "device_id", nullable = false, length = 64)
    private String deviceId;

    @Column(nullable = false, length = 100)
    private String keyword;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt = Instant.now();

    public TaskKeyword() {}
    public TaskKeyword(Long taskId, String deviceId, String keyword) {
        this.taskId = taskId;
        this.deviceId = deviceId;
        this.keyword = keyword;
        this.capturedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public String getDeviceId() { return deviceId; }
    public String getKeyword() { return keyword; }
    public Instant getCapturedAt() { return capturedAt; }
}
