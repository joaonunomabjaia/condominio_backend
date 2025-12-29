package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Bank;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class BankDTO extends BaseEntityDTO {

    private String bankName;
    private String bankFullName;
    private String bankCode;

    @Creator
    public BankDTO() {}

    public BankDTO(Bank bank) {
        super(bank);
        this.bankName = bank.getBankName();
        this.bankFullName = bank.getBankFullName();
        this.bankCode = bank.getBankCode();
    }

    public Bank toEntity() {
        Bank entity = new Bank();
        entity.setUuid(this.getUuid());
        entity.setBankName(this.bankName);
        entity.setBankFullName(this.bankFullName);
        entity.setBankCode(this.bankCode);
        return entity;
    }
}
