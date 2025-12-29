package com.tres_m.services;

import com.tres_m.entity.UploadedFile;
import com.tres_m.entity.User;
import com.tres_m.repositories.UploadedFileRepository;
import com.tres_m.util.DateUtils;
import io.micronaut.http.multipart.CompletedFileUpload;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.util.UUID;

@Singleton
public class FileUploadService {

    private final UploadedFileRepository repository;
    private final StorageService storageService;

    public FileUploadService(
            UploadedFileRepository repository,
            StorageService storageService
    ) {
        this.repository = repository;
        this.storageService = storageService;
    }

    @Transactional
    public UploadedFile upload(
            CompletedFileUpload file,
            String entityType,
            String entityUuid,
            String fileType
    ) throws IOException {

        String extension = getExtension(file.getFilename());
        String storedName = UUID.randomUUID() + "." + extension;
        String subFolder = entityType.toLowerCase() + "/";

        String relativePath = storageService.saveFile(file, subFolder, storedName);

        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setOriginalName(file.getFilename());
        uploadedFile.setStoredName(storedName);
        uploadedFile.setExtension(extension);
        uploadedFile.setContentType(String.valueOf(file.getContentType().orElse(null)));
        uploadedFile.setFileSize(file.getSize());
        uploadedFile.setFileType(fileType);
        uploadedFile.setEntityType(entityType);
        uploadedFile.setEntityUuid(entityUuid);
        uploadedFile.setRelativePath(relativePath);
        uploadedFile.setCreatedAt(DateUtils.getCurrentDate());
        uploadedFile.setCreatedBy("SYSTEM");

        return repository.save(uploadedFile);
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx > 0 ? filename.substring(idx + 1) : "";
    }
}

