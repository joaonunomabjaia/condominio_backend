package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.*;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class ComplexBankAccountDTO extends BaseEntityDTO {

    private ComplexDTO complex;
    private BankDTO bank;
    private BankBranchDTO bankBranch;
    private AccountTypeDTO accountType;

    private String accountNumber;
    private String accountName;
    private String accountNib;

    private Double accountableBalance;
    private Double availableBalance;
    private Date lastReconciliationDate;

    @Creator
    public ComplexBankAccountDTO() {}

    @Override
    public ComplexBankAccount toEntity() {
        ComplexBankAccount entity = new ComplexBankAccount();

        // BaseEntity
        entity.setUuid(this.getUuid());

        // Campos simples
        entity.setAccountNumber(this.accountNumber);
        entity.setAccountName(this.accountName);
        entity.setAccountNib(this.accountNib);
        entity.setAccountableBalance(this.accountableBalance);
        entity.setAvailableBalance(this.availableBalance);
        entity.setLastReconciliationDate(this.lastReconciliationDate);

        // Relacionamentos (somente UUIDs, sem carregar entidades)
        if (this.complex != null && this.complex.getUuid() != null) {
            Complex complex = new Complex();
            complex.setUuid(this.complex.getUuid());
            entity.setComplex(complex);
        }

        if (this.bank != null && this.bank.getUuid() != null) {
            Bank bank = new Bank();
            bank.setUuid(this.bank.getUuid());
            entity.setBank(bank);
        }

        if (this.bankBranch != null && this.bankBranch.getUuid() != null) {
            BankBranch branch = new BankBranch();
            branch.setUuid(this.bankBranch.getUuid());
            entity.setBankBranch(branch);
        }

        if (this.accountType != null && this.accountType.getUuid() != null) {
            AccountType type = new AccountType();
            type.setUuid(this.accountType.getUuid());
            entity.setAccountType(type);
        }

        return entity;
    }


    public ComplexBankAccountDTO(ComplexBankAccount entity) {
        super(entity);
        this.accountNumber = entity.getAccountNumber();
        this.accountName = entity.getAccountName();
        this.accountNib = entity.getAccountNib();
        this.accountableBalance = entity.getAccountableBalance();
        this.availableBalance = entity.getAvailableBalance();
        this.lastReconciliationDate = entity.getLastReconciliationDate();

        if (entity.getComplex() != null)
            this.complex = new ComplexDTO(entity.getComplex());
        if (entity.getBank() != null)
            this.bank = new BankDTO(entity.getBank());
        if (entity.getBankBranch() != null)
            this.bankBranch = new BankBranchDTO(entity.getBankBranch());
        if (entity.getAccountType() != null)
            this.accountType = new AccountTypeDTO(entity.getAccountType());
    }
}
