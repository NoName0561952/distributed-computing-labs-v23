package com.example.filestorageservice;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String QUEUE_NAME = "report.queue";

    @Bean
    public Queue reportQueue() {
        return new Queue(QUEUE_NAME, false);
    }
}