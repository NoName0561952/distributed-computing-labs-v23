package com.example.reportservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
class KafkaReportPublisher {
    static final String TOPIC = "reports.csv";
    private static final Logger log = LoggerFactory.getLogger(KafkaReportPublisher.class);
    private final KafkaTemplate<String, byte[]> template;

    KafkaReportPublisher(KafkaTemplate<String, byte[]> template) {
        this.template = template;
    }

    String publish(byte[] csv, String reportName) {
        String fileName = UUID.randomUUID() + "_" + reportName;
        try {
            template.send(TOPIC, fileName, csv).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw unavailable(fileName, error);
        } catch (KafkaException | org.apache.kafka.common.KafkaException | ExecutionException | TimeoutException error) {
            throw unavailable(fileName, error);
        }
        log.info("CSV-отчёт принят Kafka: {}", fileName);
        return fileName;
    }

    private ResponseStatusException unavailable(String fileName, Exception error) {
        log.warn("Не удалось подтвердить публикацию CSV-отчёта {}", fileName, error);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Kafka не подтвердила приём отчёта", error);
    }
}
