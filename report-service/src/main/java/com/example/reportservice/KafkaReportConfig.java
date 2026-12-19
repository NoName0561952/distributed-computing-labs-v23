package com.example.reportservice;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class KafkaReportConfig {
    @Bean
    NewTopic kafkaReports() {
        return TopicBuilder.name(KafkaReportPublisher.TOPIC).partitions(1).replicas(1).build();
    }
}
