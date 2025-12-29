package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "bank_branches",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"branch_name", "bank_uuid"})
        }
)
@Getter
@Setter
@Serdeable
public class BankBranch extends BaseEntity {

    @Column(name = "branch_name", length = 150, nullable = false)
    private String branchName;

    @Column(name = "branch_address_line1", length = 150)
    private String branchAddressLine1;

    @Column(name = "branch_address_line2", length = 150)
    private String branchAddressLine2;

    @Column(name = "branch_town", length = 100)
    private String branchTown;

    @Column(name = "branch_code", length = 100)
    private String branchCode;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "bank_uuid", nullable = false)
    private Bank bank;

    @Override
    public String toString() {
        return "BankBranch{" +
                "uuid='" + getUuid() + '\'' +
                ", branchName='" + branchName + '\'' +
                '}';
    }
}
