package com.tres_m.base;

import com.tres_m.api.RestAPIResponse;
import com.tres_m.util.LifeCycleStatus;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.Introspected;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
@Introspected
public abstract class BaseEntity implements RestAPIResponse, Serializable, Comparable<BaseEntity> {

//    @Id
//    @Column(name = "UUID", length = 50, nullable = false, updatable = false, unique = true)
//    private String uuid;

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "UUID", length = 50, nullable = false, updatable = false, unique = true)
    private String uuid;

    @Column(name = "CREATED_BY", length = 50, nullable = false, updatable = false)
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "UPDATED_BY", length = 50)
    private String updatedBy;

    @Column(name = "UPDATED_AT")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;


    public BaseEntity(BaseEntityDTO baseEntityDTO) {
        this.uuid = Utilities.stringHasValue(baseEntityDTO.getUuid())
                ? baseEntityDTO.getUuid()
                : UUID.randomUUID().toString();
        this.createdBy = baseEntityDTO.getCreatedBy();
        this.createdAt = baseEntityDTO.getCreatedAt();
        this.updatedBy = baseEntityDTO.getUpdatedBy();
        this.updatedAt = baseEntityDTO.getUpdatedAt();

    }

    public BaseEntity(String uuid) {
        this.uuid = uuid;
    }

    @Override
    public String toString() {
        return String.format(
                "BaseEntity{uuid='%s', createdBy='%s', createdAt=%s, updatedBy='%s', updatedAt=%s, lifeCycleStatus=%s}",
                uuid, createdBy, createdAt, updatedBy, updatedAt
        );
    }

    @Override
    public int compareTo(BaseEntity other) {
        if (this.createdAt == null || other.getCreatedAt() == null) return 0;
        return this.createdAt.compareTo(other.getCreatedAt());
    }
}
