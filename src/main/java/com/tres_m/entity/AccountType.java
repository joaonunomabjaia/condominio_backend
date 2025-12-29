package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "account_types",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"account_type_description"})
        }
)
@Getter
@Setter
@Serdeable
public class AccountType extends BaseEntity {

    @Column(name = "account_type_description", length = 100, nullable = false)
    private String accountTypeDescription;

    @Override
    public String toString() {
        return "AccountType{" +
                "uuid='" + getUuid() + '\'' +
                ", description='" + accountTypeDescription + '\'' +
                '}';
    }
}
