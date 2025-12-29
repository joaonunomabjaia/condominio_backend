package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Contribution;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class ContributionDTO extends BaseEntityDTO {

    private ComplexDTO complex;
    private PropertyDTO property;
    private ContributionStatusDTO contributionStatus;
    private ComplexBankAccountDTO payToAccount;

    private String contributionCode;
    private String contributionDescription;
    private String contributionDetails;

    private Double debitAmount;
    private Double paidAmount;
    private Double balance;

    private Date requestDate;
    private Date dueDate;
    private Date lastPaymentDate;

    private Boolean allowPartialPayment;

    @Creator
    public ContributionDTO() {}

    @Override
    public BaseEntity toEntity() {
        return null;
    }

    public ContributionDTO(Contribution entity) {
        super(entity);

        this.contributionCode = entity.getContributionCode();
        this.contributionDescription = entity.getContributionDescription();
        this.contributionDetails = entity.getContributionDetails();
        this.debitAmount = entity.getDebitAmount();
        this.paidAmount = entity.getPaidAmount();
        this.balance = entity.getBalance();
        this.requestDate = entity.getRequestDate();
        this.dueDate = entity.getDueDate();
        this.lastPaymentDate = entity.getLastPaymentDate();
        this.allowPartialPayment = entity.getAllowPartialPayment();

        this.complex = new ComplexDTO(entity.getComplex());
        this.property = new PropertyDTO(entity.getProperty());
        this.contributionStatus = new ContributionStatusDTO(entity.getContributionStatus());

        if (entity.getPayToAccount() != null)
            this.payToAccount = new ComplexBankAccountDTO(entity.getPayToAccount());
    }
}
