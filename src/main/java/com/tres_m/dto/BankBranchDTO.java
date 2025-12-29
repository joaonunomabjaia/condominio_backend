package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.BankBranch;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class BankBranchDTO extends BaseEntityDTO {

    private String branchName;
    private String branchAddressLine1;
    private String branchAddressLine2;
    private String branchTown;
    private String branchCode;

    private BankDTO bank;

    @Creator
    public BankBranchDTO() {}

    public BankBranchDTO(BankBranch branch) {
        super(branch);
        this.branchName = branch.getBranchName();
        this.branchAddressLine1 = branch.getBranchAddressLine1();
        this.branchAddressLine2 = branch.getBranchAddressLine2();
        this.branchTown = branch.getBranchTown();
        this.branchCode = branch.getBranchCode();
        if (branch.getBank() != null) {
            this.bank = new BankDTO(branch.getBank());
        }
    }

    public BankBranch toEntity() {
        BankBranch entity = new BankBranch();
        entity.setUuid(this.getUuid());
        entity.setBranchName(this.branchName);
        entity.setBranchAddressLine1(this.branchAddressLine1);
        entity.setBranchAddressLine2(this.branchAddressLine2);
        entity.setBranchTown(this.branchTown);
        entity.setBranchCode(this.branchCode);
        if (this.bank != null) {
            entity.setBank(this.bank.toEntity());
        }
        return entity;
    }
}
