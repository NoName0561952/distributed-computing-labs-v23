package com.example.filestorageservice;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
class KafkaReportConfig {
    private static final String FAILED_REPORTS = "reports.csv.failed";

    @Bean
    NewTopic failedKafkaReports() {
        return TopicBuilder.name(FAILED_REPORTS).partitions(1).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaReportErrors(KafkaTemplate<String, byte[]> template) {
        var recoverer = new DeadLetterPublishingRecoverer(template,
                (record, error) -> new TopicPartition(FAILED_REPORTS, record.partition()));
        recoverer.setFailIfSendResultIsError(true);
        var handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));
        handler.addNotRetryableExceptions(IllegalArgumentException.class);
        return handler;
    }
}
