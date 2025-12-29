package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.AccountType;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class AccountTypeDTO extends BaseEntityDTO {

    private String accountTypeDescription;

    @Creator
    public AccountTypeDTO() {}

    public AccountTypeDTO(AccountType entity) {
        super(entity);
        this.accountTypeDescription = entity.getAccountTypeDescription();
    }

    public AccountType toEntity() {
        AccountType entity = new AccountType();
        entity.setUuid(this.getUuid());
        entity.setAccountTypeDescription(this.accountTypeDescription);
        return entity;
    }
}
