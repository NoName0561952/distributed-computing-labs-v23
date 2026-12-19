package com.example.employeeservice;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletableFuture;

@Service
public class EmployeeReportService {
    private final RestTemplate storageClient;
    private final AsyncTaskExecutor executor;

    public EmployeeReportService(RestTemplate storageClient,
                                 @Qualifier("reportDownloadExecutor") AsyncTaskExecutor executor) {
        this.storageClient = storageClient;
        this.executor = executor;
    }

    public CompletableFuture<ResponseEntity<byte[]>> download(String fileName) {
        try {
            return executor.submitCompletable(() -> fetch(fileName));
        } catch (TaskRejectedException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Сервис занят", e);
        }
    }

    private ResponseEntity<byte[]> fetch(String fileName) {
        try {
            var file = storageClient.getForEntity(
                    "http://file-storage-service/api/files/reports/{fileName}", byte[].class, fileName);
            return ResponseEntity.ok()
                    .contentType(file.getHeaders().getContentType())
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            file.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                    .body(file.getBody());
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Отчёт ещё не сохранён или не существует", e);
        } catch (RestClientException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Не удалось получить отчёт из хранилища", e);
        }
    }
}
