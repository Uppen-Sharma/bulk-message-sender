package com.bulkmessage.service;

import com.bulkmessage.model.MessageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class MessageService {
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    @Autowired
    private DatabaseService databaseService;
    
    @Value("${app.message.batch-size}")
    private int batchSize;

    public List<Map<String, Object>> generatePreview(MessageRequest request) {
        try {
            List<Map<String, Object>> data = databaseService.previewData(request.getTableSelections());
            
            return data.stream()
                .map(row -> {
                    String message = generateMessage(request.getMessageTemplate(), row);
                    Map<String, Object> preview = new HashMap<>(row);
                    preview.put("generatedMessage", message);
                    return preview;
                })
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Error generating preview: " + e.getMessage(), e);
        }
    }

    public void sendBulkMessages(MessageRequest request) {
        try {
            List<Map<String, Object>> allData = databaseService.fetchData(request.getTableSelections());

            int totalMessages = allData.size();
            int numBatches = (int) Math.ceil((double) totalMessages / batchSize);

            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (int i = 0; i < numBatches; i++) {
                int start = i * batchSize;
                int end = Math.min(start + batchSize, totalMessages);
                List<Map<String, Object>> batch = allData.subList(start, end);
                
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        batch.forEach(row -> {
                            try {
                                String message = generateMessage(request.getMessageTemplate(), row);
                                kafkaTemplate.send("bulk-messages", message)
                                    .whenComplete((result, ex) -> {
                                        if (ex != null) {
                                            throw new RuntimeException("Failed to send message to Kafka: " + ex.getMessage(), ex);
                                        }
                                    });
                            } catch (Exception e) {
                                throw new RuntimeException("Error processing message: " + e.getMessage(), e);
                            }
                        });
                    } catch (Exception e) {
                        throw new RuntimeException("Error processing batch: " + e.getMessage(), e);
                    }
                });
                
                futures.add(future);
            }

            // Wait for all futures to complete, but with a timeout
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .orTimeout(5, TimeUnit.MINUTES)
                .join();
        } catch (Exception e) {
            throw new RuntimeException("Error sending bulk messages: " + e.getMessage(), e);
        }
    }

    private String generateMessage(String template, Map<String, Object> data) {
        String message = template;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", 
                entry.getValue() != null ? entry.getValue().toString() : "");
        }
        return message;
    }
}
