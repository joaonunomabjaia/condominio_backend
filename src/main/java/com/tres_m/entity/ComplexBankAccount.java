package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(
        name = "complex_bank_accounts",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"account_number", "complex_uuid"})
        }
)
@Getter
@Setter
@Serdeable
public class ComplexBankAccount extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "complex_uuid", nullable = false)
    private Complex complex;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "bank_uuid", nullable = false)
    private Bank bank;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "bank_branch_uuid", nullable = false)
    private BankBranch bankBranch;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "account_type_uuid", nullable = false)
    private AccountType accountType;

    @Column(name = "account_number", length = 50, nullable = false)
    private String accountNumber;

    @Column(name = "account_name", length = 150)
    private String accountName;

    @Column(name = "account_nib", length = 50)
    private String accountNib;

    @Column(name = "accountable_balance")
    private Double accountableBalance = 0.0;

    @Column(name = "available_balance")
    private Double availableBalance = 0.0;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_reconciliation_date")
    private Date lastReconciliationDate;

    @Override
    public String toString() {
        return "ComplexBankAccount{" +
                "uuid='" + getUuid() + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                '}';
    }
}
