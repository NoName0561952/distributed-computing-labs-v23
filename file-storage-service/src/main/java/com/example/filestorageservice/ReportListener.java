package com.example.filestorageservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;

@Component
public class ReportListener {
    private static final Logger log = LoggerFactory.getLogger(ReportListener.class);
    private static final Pattern FILE_NAME = Pattern.compile(
            "[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}_employees_(report|details)\\.csv");

    private final Path storageDirectory;

    static boolean isReportFileName(String fileName) {
        return FILE_NAME.matcher(fileName).matches();
    }

    public ReportListener(@Value("${file.storage.path}") String storagePath) {
        this.storageDirectory = Path.of(storagePath);
    }

    @RabbitListener(queues = RabbitConfig.REPORT_QUEUE)
    public void receiveReport(Message message) throws IOException {
        Object header = message.getMessageProperties().getHeaders().get("report-filename");
        if (!(header instanceof String fileName) || !isReportFileName(fileName)) {
            throw new AmqpRejectAndDontRequeueException("Недопустимое имя файла отчёта");
        }

        Path destination = storageDirectory.resolve(fileName);
        if (Files.exists(destination)) {
            log.info("Отчёт уже сохранён: {}", fileName);
            return;
        }

        Files.createDirectories(storageDirectory);
        Path temporary = Files.createTempFile(storageDirectory, ".report-", ".tmp");
        try {
            Files.write(temporary, message.getBody());
            Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temporary);
        }

        log.info("CSV-отчёт сохранён из очереди {}: {}", RabbitConfig.REPORT_QUEUE, fileName);
    }
}
