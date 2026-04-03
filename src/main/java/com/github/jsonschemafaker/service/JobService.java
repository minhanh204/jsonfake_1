package com.github.jsonschemafaker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.jsonschemafaker.enums.JobStatus;
import com.github.jsonschemafaker.generators.JsonSchemaFaker;
import com.github.jsonschemafaker.model.JobMetrics;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

@Service
public class JobService {
    private final Map<String, Boolean> stopFlags = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * SỬA: Thêm tham số Consumer<JobMetrics> onUpdate để callback về Controller đẩy SSE
     */
    public void startJob(String jobId, Map<String, Object> config, JobMetrics metrics, Consumer<JobMetrics> onUpdate) {
        CompletableFuture.runAsync(() -> {
            ExecutorService executor = null;
            try {
                // 1. Lấy dữ liệu từ config
                Object schemaObj = config.get("schema");
                String schemaStr = (schemaObj instanceof String) ? (String) schemaObj : objectMapper.writeValueAsString(schemaObj);

                long n = Long.parseLong(config.get("n").toString());
                int t = Integer.parseInt(config.get("t").toString());
                int batchSize = Integer.parseInt(config.getOrDefault("batchSize", 1000).toString());
                
                String uri = config.get("mongodbUri").toString();
                String dbName = config.get("dbName").toString();
                String collName = config.get("collectionName").toString();

                // 2. Thiết lập trạng thái ban đầu
                stopFlags.put(jobId, false);
                metrics.setStatus(JobStatus.RUNNING);
                onUpdate.accept(metrics); // Gửi tin nhắn đầu tiên báo hiệu đã RUNNING

                executor = Executors.newFixedThreadPool(t);
                AtomicLong insertedCount = new AtomicLong(0);

                try (MongoClient mongoClient = MongoClients.create(uri)) {
                    MongoDatabase db = mongoClient.getDatabase(dbName);
                    MongoCollection<Document> collection = db.getCollection(collName);

                    // Test kết nối
                    db.runCommand(new Document("ping", 1));

                    List<CompletableFuture<Void>> futures = new ArrayList<>();

                    for (int i = 0; i < t; i++) {
                        futures.add(CompletableFuture.runAsync(() -> {
                            JsonSchemaFaker faker = new JsonSchemaFaker();
                            List<Document> batch = new ArrayList<>();
                            
                            try {
                                while (insertedCount.get() < n && !stopFlags.getOrDefault(jobId, false)) {
                                    String json = faker.generate(schemaStr).toString();
                                    batch.add(Document.parse(json));

                                    if (batch.size() >= batchSize || (insertedCount.get() + batch.size()) >= n) {
                                        long remaining = n - insertedCount.get();
                                        if (batch.size() > remaining) {
                                            batch = batch.subList(0, (int) remaining);
                                        }
                                        
                                        if (!batch.isEmpty()) {
                                            collection.insertMany(batch);
                                            long batchCount = batch.size();
                                            insertedCount.addAndGet(batchCount);
                                            
                                            // Cập nhật Model
                                            metrics.addInserted(batchCount); 
                                            
                                            // Gửi update qua SSE thông qua callback
                                            onUpdate.accept(metrics);
                                            
                                            batch.clear();
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                metrics.addError("Thread error: " + e.getMessage());
                                metrics.setStatus(JobStatus.FAILED);
                            }
                        }, executor));
                    }

                    // Đợi các thread hoàn thành
                    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
                }
            } catch (Exception e) {
                metrics.addError("Job error: " + e.getMessage());
                metrics.terminate(JobStatus.FAILED);
            } finally {
                // 3. Chốt trạng thái kết thúc
                if (stopFlags.getOrDefault(jobId, false)) {
                    metrics.terminate(JobStatus.STOPPED);
                } else if (metrics.getStatus() == JobStatus.RUNNING) {
                    metrics.terminate(JobStatus.COMPLETED);
                }
                
                // Gửi bản tin cuối cùng (kèm endTime) để đóng stream
                onUpdate.accept(metrics);
                
                if (executor != null) executor.shutdown();
                stopFlags.remove(jobId);
            }
        });
    }

    public void stopJob(String jobId) {
        stopFlags.put(jobId, true);
    }
}