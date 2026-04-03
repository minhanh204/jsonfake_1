package com.github.jsonschemafaker.model;

import com.github.jsonschemafaker.enums.JobStatus;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class JobMetrics {
    private final String jobId;
    private final long totalRecords;
    private final long startTime;
    private final AtomicLong insertedRecords = new AtomicLong(0);
    private final List<String> lastErrors = Collections.synchronizedList(new ArrayList<>());
    
    public JobMetrics(){
        this.jobId = UUID.randomUUID().toString();
        this.totalRecords = 0;
        this.startTime = System.currentTimeMillis();
    }
    
    // Sử dụng Enum thay cho String
    private volatile JobStatus status = JobStatus.RUNNING;
    private Long endTime = null;
    private Map<String, Object> config;

    public JobMetrics(String jobId, long totalRecords, Map<String, Object> config) {
        this.jobId = jobId;
        this.totalRecords = totalRecords;
        this.config = config;
        this.startTime = System.currentTimeMillis();
    }

    /**
     * Chốt trạng thái cuối cùng và thời gian kết thúc.
     * @param finalStatus Trạng thái kết thúc (COMPLETED, STOPPED, FAILED)
     */
    public void terminate(JobStatus finalStatus) {
        this.status = finalStatus;
        this.endTime = System.currentTimeMillis();
    }

    // Overload để hỗ trợ gọi không tham số (mặc định là STOPPED)
    public void terminate() {
        this.terminate(JobStatus.STOPPED);
    }

    // --- Getters cho Jackson (Frontend Vue) ---
    
    public String getJobId() { return jobId; }
    
    public JobStatus getStatus() { return status; }
    
    public long getTotalRecords() { return totalRecords; }
    
    public long getInsertedRecords() { return insertedRecords.get(); }
    
    public long getStartTime() { return startTime; }
    
    public Long getEndTime() { return endTime; }

    /**
     * Tính toán số giây đã trôi qua.
     * Nếu job đang chạy, tính từ startTime đến hiện tại.
     * Nếu job đã xong, tính từ startTime đến endTime.
     */
    public long getElapsedSeconds() {
        long currentEnd = (endTime != null) ? endTime : System.currentTimeMillis();
        long elapsed = (currentEnd - startTime) / 1000;
        return Math.max(1, elapsed); // Tránh chia cho 0
    }

    /**
     * Records Per Second (RPS)
     */
    public double getRps() {
        double rps = (double) insertedRecords.get() / getElapsedSeconds();
        return Math.round(rps * 100.0) / 100.0; 
    }

    /**
     * Tính phần trăm hoàn thành
     */
    public double getProgress() {
        if (totalRecords <= 0) return 0;
        double progress = (double) insertedRecords.get() / totalRecords * 100;
        return Math.round(progress * 100.0) / 100.0;
    }

    // --- Helpers cho Service ---
    
    public void setStatus(JobStatus status) { this.status = status; }
    
    public void addInserted(long delta) { this.insertedRecords.addAndGet(delta); }
    
    public Map<String, Object> getConfig() { return config; }
    
    public List<String> getLastErrors() { return lastErrors; }
    
    public void addError(String error) {
        if (lastErrors.size() > 20) lastErrors.remove(0); // Giới hạn log lỗi trong memory
        lastErrors.add(error);
    }
}