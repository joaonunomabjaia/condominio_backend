package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "banks",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"bank_name"})
        }
)
@Getter
@Setter
@Serdeable
public class Bank extends BaseEntity {

    @Column(name = "bank_name", length = 100, nullable = false)
    private String bankName;

    @Column(name = "bank_full_name", length = 255)
    private String bankFullName;

    @Column(name = "bank_code", length = 50)
    private String bankCode;

    @Override
    public String toString() {
        return "Bank{" +
                "uuid='" + getUuid() + '\'' +
                ", bankName='" + bankName + '\'' +
                ", bankCode='" + bankCode  + '\'' +
                '}';
    }
}
