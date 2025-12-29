package com.tres_m.services;

import io.micronaut.context.annotation.Value;
import io.micronaut.http.multipart.CompletedFileUpload;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Singleton
public class StorageService {

    @Value("${storage.upload.base-path}")
    private String basePath;

    public String saveFile(
            CompletedFileUpload file,
            String subFolder,
            String storedName
    ) throws IOException {

        Path targetDir = Paths.get(basePath, subFolder);
        Files.createDirectories(targetDir);

        Path targetFile = targetDir.resolve(storedName);
        Files.copy(file.getInputStream(), targetFile);

        return subFolder + storedName;
    }

    public void deleteFile(String relativePath) throws IOException {
        Path filePath = Paths.get(basePath, relativePath);
        Files.deleteIfExists(filePath);
    }
}

