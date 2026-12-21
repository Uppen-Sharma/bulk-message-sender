package com.bulkmessage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BulkMessageSenderApplication {
    public static void main(String[] args) {
        SpringApplication.run(BulkMessageSenderApplication.class, args);
    }
}
