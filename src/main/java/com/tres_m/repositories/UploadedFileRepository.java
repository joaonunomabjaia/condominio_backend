package com.tres_m.repositories;

import com.tres_m.entity.UploadedFile;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFile, String> {
    List<UploadedFile> findByEntityTypeAndEntityUuid(
            String entityType,
            String entityUuid
    );

    List<UploadedFile> findByEntityTypeAndEntityUuidOrderByCreatedAtDesc(
            String entityType,
            String entityUuid
    );
}
