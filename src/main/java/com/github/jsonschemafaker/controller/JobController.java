package com.github.jsonschemafaker.controller;

import com.github.jsonschemafaker.enums.JobStatus;
import com.github.jsonschemafaker.model.JobMetrics;
import com.github.jsonschemafaker.service.JobService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Lưu metrics trong memory
    private final Map<String, JobMetrics> jobs = new ConcurrentHashMap<>();

    @Autowired
    private JobService jobService;

    /**
     * POST /api/jobs: Tạo job mới
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> createJob(@RequestBody Map<String, Object> request) {
        String jobId = UUID.randomUUID().toString();
        long n = Long.parseLong(request.getOrDefault("n", 0).toString()); 
        
        // Khởi tạo metrics ở trạng thái PENDING
        JobMetrics metrics = new JobMetrics(jobId, n, request);
        metrics.setStatus(JobStatus.PENDING); 
        
        jobs.put(jobId, metrics);
        
        Map<String, String> response = new HashMap<>();
        response.put("jobId", jobId);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/jobs/{jobId}/start: Bắt đầu thực thi job
     */
    @PostMapping("/{jobId}/start")
public ResponseEntity<?> startJob(@PathVariable String jobId) {
    JobMetrics metrics = jobs.get(jobId);
    if (metrics == null) return ResponseEntity.notFound().build();

    try {
        Map<String, Object> config = metrics.getConfig();
        Object schemaObj = config.get("schema");
        
        // Chuẩn hóa schema thành String để Faker xử lý
        config.put("schema", objectMapper.writeValueAsString(schemaObj));
        
        // Cập nhật trạng thái trước khi bắt đầu
        metrics.setStatus(JobStatus.RUNNING);
        
        // SỬA TẠI ĐÂY: Truyền 4 tham số vào jobService.startJob
        // Tham số cuối là Consumer (callback) để đẩy SSE mỗi khi có update
        new Thread(() -> jobService.startJob(
            jobId, 
            config, 
            metrics, 
            (updatedMetrics) -> this.sendUpdate(jobId, updatedMetrics)
        )).start();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Job started");
        response.put("jobId", jobId);
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
    }
}

    /**
     * POST /api/jobs/{jobId}/stop: Dừng job
     */
    @PostMapping("/{jobId}/stop")
    public ResponseEntity<?> stopJob(@PathVariable String jobId) {
        JobMetrics metrics = jobs.get(jobId);
        if (metrics == null) return ResponseEntity.notFound().build();

        jobService.stopJob(jobId); 
        metrics.setStatus(JobStatus.STOPPED);
        metrics.terminate(); // Giả định hàm terminate() của bạn sẽ chốt endTime
        
        // Gửi cập nhật cuối cùng để đóng SSE ở phía client
        sendUpdate(jobId, metrics);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Job stopped");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/jobs/{jobId}: Lấy trạng thái hiện tại
     */
    @GetMapping("/{jobId}")
    public ResponseEntity<JobMetrics> getJobStatus(@PathVariable String jobId) {
        JobMetrics metrics = jobs.get(jobId);
        return metrics != null ? ResponseEntity.ok(metrics) : ResponseEntity.notFound().build();
    }

    /**
     * GET /api/jobs/{jobId}/stream: Đăng ký nhận realtime metrics
     */
    @GetMapping(value = "/{jobId}/stream", produces = "text/event-stream")
    public SseEmitter streamJobStatus(@PathVariable String jobId) {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L); 
        
        if (!jobs.containsKey(jobId)) {
            emitter.complete();
            return emitter;
        }

        this.emitters.put(jobId, emitter);

        emitter.onCompletion(() -> this.emitters.remove(jobId));
        emitter.onTimeout(() -> this.emitters.remove(jobId));
        emitter.onError((e) -> this.emitters.remove(jobId));

        return emitter;
    }

    /**
     * Đẩy dữ liệu qua SSE và tự động đóng nếu job kết thúc
     */
    public void sendUpdate(String jobId, JobMetrics metrics) {
        SseEmitter emitter = emitters.get(jobId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("job-metrics")
                        .data(metrics));
                
                // Nếu job không còn RUNNING (COMPLETED, STOPPED, FAILED), đóng kết nối
                if (metrics.getStatus() != JobStatus.RUNNING && metrics.getStatus() != JobStatus.PENDING) {
                    emitter.complete();
                    emitters.remove(jobId);
                }
            } catch (IOException e) {
                emitters.remove(jobId);
            }
        }
    }
}