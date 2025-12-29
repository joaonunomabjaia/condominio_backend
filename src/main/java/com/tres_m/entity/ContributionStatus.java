package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "contribution_statuses",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"contribution_description"})
        }
)
@Getter
@Setter
@Serdeable
public class ContributionStatus extends BaseEntity {

    @Column(name = "contribution_description", length = 100, nullable = false)
    private String contributionDescription;

    @Override
    public String toString() {
        return "ContributionStatus{" +
                "uuid='" + getUuid() + '\'' +
                ", description='" + contributionDescription + '\'' +
                '}';
    }
}
