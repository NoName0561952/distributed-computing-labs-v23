package com.example.filestorageservice;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;

@Component
public class ReportListener {
    static final String KAFKA_TOPIC = "reports.csv";
    private static final Logger log = LoggerFactory.getLogger(ReportListener.class);
    private static final Pattern FILE_NAME = Pattern.compile(
            "[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}_employees_(report|details)\\.csv");

    private final Path storageDirectory;

    public ReportListener(@Value("${file.storage.path}") String storagePath) {
        this.storageDirectory = Path.of(storagePath);
    }

    @RabbitListener(queues = RabbitConfig.REPORT_QUEUE)
    public void receiveReport(Message message) throws IOException {
        Object header = message.getMessageProperties().getHeaders().get("report-filename");
        if (!(header instanceof String fileName) || !FILE_NAME.matcher(fileName).matches()) {
            throw new AmqpRejectAndDontRequeueException("Недопустимое имя файла отчёта");
        }
        save(fileName, message.getBody(), "rabbitmq");
    }

    @KafkaListener(topics = KAFKA_TOPIC)
    public void receiveKafkaReport(ConsumerRecord<String, byte[]> record) throws IOException {
        if (record.key() == null || !FILE_NAME.matcher(record.key()).matches() || record.value() == null) {
            throw new IllegalArgumentException("Некорректное сообщение отчёта");
        }
        save(record.key(), record.value(), "kafka");
    }

    private void save(String fileName, byte[] csv, String broker) throws IOException {
        Path destination = storageDirectory.resolve(fileName);
        if (Files.exists(destination)) {
            log.info("Отчёт уже сохранён: {}", fileName);
            return;
        }

        Files.createDirectories(storageDirectory);
        Path temporary = Files.createTempFile(storageDirectory, ".report-", ".tmp");
        try {
            Files.write(temporary, csv);
            Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temporary);
        }

        log.info("CSV-отчёт сохранён через {}: {}", broker, fileName);
    }
}
