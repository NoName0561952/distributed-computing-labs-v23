package com.example.filestorageservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Value("${file.storage.path}")
    private String storagePath;

    @GetMapping("/reports/{fileName}")
    public ResponseEntity<Resource> downloadReport(@PathVariable String fileName) {
        if (!ReportListener.isReportFileName(fileName)) {
            return ResponseEntity.notFound().build();
        }
        Path file = Path.of(storagePath).resolve(fileName);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            return ResponseEntity.notFound().build();
        }
        log.info("CSV-отчёт выдан: {}", fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .body(new FileSystemResource(file));
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Файл пуст");
        }

        try {
            Path dir = Paths.get(storagePath);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            String originalName = file.getOriginalFilename();
            String uniqueName = UUID.randomUUID() + "_" + originalName;
            Path filePath = dir.resolve(uniqueName);

            file.transferTo(filePath.toFile());
            log.info("Файл сохранён: {}", uniqueName);

            return ResponseEntity.ok("Файл сохранен: " + uniqueName);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Ошибка сохранения: " + e.getMessage());
        }
    }
}
