package com.example.filestorageservice;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    static final String REPORT_QUEUE = "reports.csv";
    static final String FAILED_REPORT_QUEUE = "reports.csv.failed";

    @Bean
    Queue reportQueue() {
        return QueueBuilder.durable(REPORT_QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(FAILED_REPORT_QUEUE)
                .build();
    }

    @Bean
    Queue failedReportQueue() {
        return QueueBuilder.durable(FAILED_REPORT_QUEUE).build();
    }
}
