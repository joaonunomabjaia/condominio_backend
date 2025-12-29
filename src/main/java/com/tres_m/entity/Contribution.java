package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(
        name = "contributions",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"contribution_code"})
        }
)
@Getter
@Setter
@Serdeable
public class Contribution extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "complex_uuid", nullable = false)
    private Complex complex;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "property_uuid", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "contribution_status_uuid", nullable = false)
    private ContributionStatus contributionStatus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pay_to_account_uuid")
    private ComplexBankAccount payToAccount;

    @Column(name = "contribution_code", length = 50, nullable = false)
    private String contributionCode;

    @Column(name = "contribution_description", length = 255)
    private String contributionDescription;

    @Column(name = "contribution_details", columnDefinition = "text")
    private String contributionDetails;

    @Column(name = "debit_amount", nullable = false)
    private Double debitAmount = 0.0;

    @Column(name = "paid_amount")
    private Double paidAmount = 0.0;

    @Column(name = "balance")
    private Double balance = 0.0;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "request_date")
    private Date requestDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "due_date")
    private Date dueDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_payment_date")
    private Date lastPaymentDate;

    @Column(name = "allow_partial_payment")
    private Boolean allowPartialPayment = Boolean.FALSE;

    @Override
    public String toString() {
        return "Contribution{" +
                "uuid='" + getUuid() + '\'' +
                ", code='" + contributionCode + '\'' +
                ", debitAmount=" + debitAmount +
                ", balance=" + balance +
                '}';
    }
}
