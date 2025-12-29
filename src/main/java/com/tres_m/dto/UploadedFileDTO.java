package com.tres_m.dto;

import com.tres_m.entity.UploadedFile;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;

@Getter
@Serdeable
public class UploadedFileDTO {

    private final String uuid;
    private final String originalName;
    private final String fileType;
    private final String entityType;
    private final String entityUuid;

    public UploadedFileDTO(UploadedFile file) {
        this.uuid = file.getUuid();
        this.originalName = file.getOriginalName();
        this.fileType = file.getFileType();
        this.entityType = file.getEntityType();
        this.entityUuid = file.getEntityUuid();
    }
}
