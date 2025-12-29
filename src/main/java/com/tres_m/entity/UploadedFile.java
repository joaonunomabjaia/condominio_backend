package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "uploaded_files")
@Getter
@Setter
@Serdeable
@Introspected
public class UploadedFile extends BaseEntity {

    @Column(name = "original_name", nullable = false)
    private String originalName;

    @Column(name = "stored_name", nullable = false, unique = true)
    private String storedName;

    @Column(name = "file_extension", length = 10)
    private String extension;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_type", length = 50)
    private String fileType;
    // IMAGE, PDF, RECEIPT, INVOICE, OTHER

    @Column(name = "relative_path", nullable = false)
    private String relativePath;

    /** Associação genérica */
    @Column(name = "entity_type", length = 50)
    private String entityType;
    // SERVICE, PROPERTY, INVOICE, USER

    @Column(name = "entity_uuid")
    private String entityUuid;

    @Override
    public String toString() {
        return "UploadedFile{" +
                "originalName='" + originalName + '\'' +
                ", storedName='" + storedName + '\'' +
                ", extension='" + extension + '\'' +
                ", contentType='" + contentType + '\'' +
                ", fileSize=" + fileSize +
                ", fileType='" + fileType + '\'' +
                ", relativePath='" + relativePath + '\'' +
                ", entityType='" + entityType + '\'' +
                ", entityUuid='" + entityUuid + '\'' +
                '}';
    }
}

