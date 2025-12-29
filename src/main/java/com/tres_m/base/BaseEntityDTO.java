package com.tres_m.base;

import com.tres_m.api.RestAPIResponse;
import com.tres_m.util.LifeCycleStatus;
import io.micronaut.core.annotation.Creator;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Serdeable
@Introspected
@Data
public abstract class BaseEntityDTO implements Serializable, RestAPIResponse {

    private String uuid;
    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;

    @Creator
    public BaseEntityDTO() {
        // padrão Micronaut Serde
    }

    public BaseEntityDTO(BaseEntity baseEntity) {
        if (baseEntity != null) {
            this.uuid = baseEntity.getUuid();
            this.createdAt = baseEntity.getCreatedAt();
            this.updatedAt = baseEntity.getUpdatedAt();
            this.createdBy = baseEntity.getCreatedBy();
            this.updatedBy = baseEntity.getUpdatedBy();
        }
    }

    public abstract BaseEntity toEntity();
}
