package com.bulkmessage.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    
    @Value("${app.message.batch-size}")
    private int batchSize;

    @Bean
    public NewTopic messagesTopic() {
        return TopicBuilder.name("bulk-messages")
                .partitions(10)
                .replicas(1)
                .build();
    }
}
