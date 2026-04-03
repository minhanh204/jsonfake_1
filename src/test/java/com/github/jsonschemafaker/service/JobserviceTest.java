package com.github.jsonschemafaker.service;

import com.github.jsonschemafaker.enums.JobStatus;
import com.github.jsonschemafaker.model.JobMetrics;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class JobServiceTest {
    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService();
    }

    // @Test
    // @DisplayName("1. Test Start/Stop: Dừng trong < 2 giây")
    // void testStartStopJob() throws InterruptedException {
    //     try (MockedStatic<MongoClients> mockedMongo = mockStatic(MongoClients.class)) {
    //         setupMockMongo(mockedMongo);
            
    //         JobMetrics metrics = new JobMetrics();
    //         CountDownLatch latch = new CountDownLatch(1);
    //         Map<String, Object> config = createConfig(100000, 100);

    //         jobService.startJob("job-stop", config, metrics, m -> {
    //             if (m.getStatus() == JobStatus.STOPPED) latch.countDown();
    //         });

    //         Thread.sleep(200);
    //         jobService.stopJob("job-stop");

    //         boolean finished = latch.await(10, TimeUnit.SECONDS);
    //         assertTrue(finished, "Job không dừng đúng hạn");
    //         assertEquals(JobStatus.STOPPED, metrics.getStatus());
    //     }
    // }

    // @Test
    // @DisplayName("2. Test Insert Batch: Kiểm tra số lượng")
    // void testInsertBatchSuccess() throws InterruptedException {
    //     try (MockedStatic<MongoClients> mockedMongo = mockStatic(MongoClients.class)) {
    //         setupMockMongo(mockedMongo);
            
    //         JobMetrics metrics = new JobMetrics(); // Tạo mới để tránh lỗi 15 records
    //         CountDownLatch latch = new CountDownLatch(1);

    //         jobService.startJob("job-success", createConfig(10, 5), metrics, m -> {
    //             if (m.getStatus() == JobStatus.COMPLETED) latch.countDown();
    //         });

    //         latch.await(3, TimeUnit.SECONDS);
    //         assertEquals(10, metrics.getInsertedRecords(), "Số lượng insert phải chính xác là 100");
    //     }
    // }

    @Test
    @DisplayName("3. Test Lỗi MongoDB: Chuyển sang FAILED")
    void testMongoError() throws InterruptedException {
        try (MockedStatic<MongoClients> mockedMongo = mockStatic(MongoClients.class)) {
            // Ép ném lỗi khi kết nối
            mockedMongo.when(() -> MongoClients.create(anyString()))
                       .thenThrow(new RuntimeException("Connection Lost"));

            JobMetrics metrics = new JobMetrics();
            CountDownLatch latch = new CountDownLatch(1);

            jobService.startJob("job-err", createConfig(10, 5), metrics, m -> {
                if (m.getStatus() == JobStatus.FAILED) latch.countDown();
            });

            latch.await(2, TimeUnit.SECONDS);
            assertEquals(JobStatus.FAILED, metrics.getStatus(), "Status phải là FAILED");
        }
    }

    // Helpers
    private Map<String, Object> createConfig(long n, int batch) {
        Map<String, Object> config = new HashMap<>();
        config.put("mongodbUri", "mongodb://localhost:27017");
        config.put("dbName", "testdb");
        config.put("collectionName", "testcoll");
        config.put("n", n);
        config.put("batchSize", batch);
        return config;
    }

    private void setupMockMongo(MockedStatic<MongoClients> mocked) {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase db = mock(MongoDatabase.class);
        MongoCollection coll = mock(MongoCollection.class);
        
        mocked.when(() -> MongoClients.create(anyString())).thenReturn(client);
        when(client.getDatabase(anyString())).thenReturn(db);
        when(db.getCollection(anyString())).thenReturn(coll);
    }
}