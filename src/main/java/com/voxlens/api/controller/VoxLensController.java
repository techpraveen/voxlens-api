package com.voxlens.api.controller;

import com.voxlens.api.dto.HealthResponse;
import com.voxlens.api.entity.*;
import com.voxlens.api.repository.*;
import com.voxlens.api.service.PhotoStorageService;
import jakarta.transaction.Transactional;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class VoxLensController {

    private final DeviceConsentRepository consentRepo;
    private final TaskItemRepository taskRepo;
    private final TaskKeywordRepository keywordRepo;
    private final PhotoStorageService photoService;

    public VoxLensController(DeviceConsentRepository consentRepo, TaskItemRepository taskRepo,
                             TaskKeywordRepository keywordRepo, PhotoStorageService photoService) {
        this.consentRepo = consentRepo;
        this.taskRepo = taskRepo;
        this.keywordRepo = keywordRepo;
        this.photoService = photoService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse("UP", "voxlens-api", Instant.now()));
    }

    @PostMapping("/consent")
    public ResponseEntity<DeviceConsent> saveConsent(@RequestBody Map<String, Object> body) {
        String deviceId = body.get("deviceId").toString();
        boolean consentGiven = Boolean.parseBoolean(body.get("consentGiven").toString());
        String version = body.getOrDefault("consentVersion", "v1.0").toString();
        return ResponseEntity.ok(consentRepo.save(new DeviceConsent(deviceId, consentGiven, version)));
    }

    @PostMapping(value = "/tasks", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TaskItem> createTask(
            @RequestParam("deviceId") String deviceId,
            @RequestParam("title") String title,
            @RequestParam(value = "keywords", required = false) List<String> keywords,
            @RequestParam(value = "reminderAt", required = false) String reminderAt,
            @RequestPart(value = "photo", required = false) MultipartFile photo
    ) throws IOException {
        DeviceConsent consent = consentRepo.findById(deviceId)
                .orElseGet(() -> consentRepo.save(new DeviceConsent(deviceId, false, "v1.0")));

        TaskItem task = new TaskItem();
        task.setDeviceId(deviceId);
        task.setTitle(title.trim());

        if (reminderAt != null && !reminderAt.isBlank()) {
            task.setReminderAt(Instant.parse(reminderAt));
        }
        if (photo != null && !photo.isEmpty()) {
            task.setImageUrl(photoService.uploadPhoto(photo));
        }
        if (keywords != null && !keywords.isEmpty()) {
            List<String> clean = keywords.stream().map(k -> k.trim().toLowerCase()).filter(k -> !k.isEmpty()).distinct().toList();
            task.setKeywordsCsv(String.join(",", clean));
        }

        TaskItem savedTask = taskRepo.save(task);

        if (consent.isConsentGiven() && keywords != null && !keywords.isEmpty()) {
            List<TaskKeyword> entities = keywords.stream()
                    .map(k -> k.trim().toLowerCase())
                    .filter(k -> !k.isEmpty())
                    .distinct()
                    .map(k -> new TaskKeyword(savedTask.getId(), deviceId, k))
                    .toList();
            keywordRepo.saveAll(entities);
        }

        return ResponseEntity.ok(savedTask);
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<TaskItem>> getTasks(@RequestParam("deviceId") String deviceId) {
        return ResponseEntity.ok(taskRepo.findByDeviceIdOrderByPinnedDescCreatedAtDesc(deviceId));
    }

    @PatchMapping("/tasks/{id}")
    public ResponseEntity<TaskItem> updateTask(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return taskRepo.findById(id).map(task -> {
            if (updates.containsKey("completed")) task.setCompleted(Boolean.parseBoolean(updates.get("completed").toString()));
            if (updates.containsKey("pinned")) task.setPinned(Boolean.parseBoolean(updates.get("pinned").toString()));
            return ResponseEntity.ok(taskRepo.save(task));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/data/{deviceId}")
    @Transactional
    public ResponseEntity<Void> wipeDeviceData(@PathVariable String deviceId) {
        keywordRepo.deleteByDeviceId(deviceId);
        taskRepo.deleteByDeviceId(deviceId);
        consentRepo.deleteById(deviceId);
        return ResponseEntity.noContent().build();
    }
}
