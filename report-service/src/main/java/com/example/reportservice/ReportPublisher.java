package com.example.reportservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class ReportPublisher {
    private static final Logger log = LoggerFactory.getLogger(ReportPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public ReportPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public String publish(byte[] csv, String reportName) {
        String reportId = UUID.randomUUID().toString();
        String fileName = reportId + "_" + reportName;
        MessageProperties properties = new MessageProperties();
        properties.setMessageId(reportId);
        properties.setHeader("report-filename", fileName);
        properties.setContentType("text/csv");
        properties.setContentEncoding(StandardCharsets.UTF_8.name());
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        CorrelationData correlation = new CorrelationData(reportId);

        try {
            rabbitTemplate.send(RabbitConfig.REPORT_QUEUE, new Message(csv, properties), correlation);
            var confirmation = correlation.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirmation.isAck() || correlation.getReturned() != null) {
                log.warn("RabbitMQ не принял отчёт {}", fileName);
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "RabbitMQ не принял отчёт");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(fileName, e);
        } catch (AmqpException | ExecutionException | TimeoutException e) {
            throw unavailable(fileName, e);
        }

        log.info("CSV-отчёт принят очередью {}: {}", RabbitConfig.REPORT_QUEUE, fileName);
        return fileName;
    }

    private ResponseStatusException unavailable(String fileName, Exception error) {
        log.warn("Не удалось подтвердить публикацию CSV-отчёта {}", fileName, error);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Не удалось подтвердить приём отчёта", error);
    }
}
