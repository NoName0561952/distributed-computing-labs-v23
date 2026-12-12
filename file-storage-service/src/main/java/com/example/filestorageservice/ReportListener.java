package com.example.filestorageservice;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
public class ReportListener {

    @Value("${file.storage.path}")
    private String storagePath;

    @RabbitListener(queues = RabbitConfig.QUEUE_NAME)
    public void receiveReport(byte[] csvData) {
        try {
            System.out.println("Получено сообщение из очереди. Начинаю обработку...");
            
            // Искусственная задержка 3 секунды для демонстрации очереди
            Thread.sleep(20000);
            
            Path dir = Paths.get(storagePath);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            String uniqueName = UUID.randomUUID() + "_employees_report.csv";
            Path filePath = dir.resolve(uniqueName);

            Files.write(filePath, csvData);

            System.out.println("Файл успешно сохранен из очереди: " + uniqueName);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Восстанавливаем статус прерывания
            System.err.println("Обработка была прервана: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Ошибка сохранения файла из очереди: " + e.getMessage());
        }
    }
}