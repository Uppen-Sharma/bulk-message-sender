package com.bulkmessage.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MessageConsumer {

    @KafkaListener(topics = "bulk-messages", concurrency = "10")
    public void processMessage(String message) {
        // Here you would integrate with your SMS API provider
        // For demonstration, we'll just log the message
        log.info("Processing message: {}", message);
        
        // Add your SMS API integration code here
        // Example:
        // smsApiService.sendMessage(message);
    }
}
