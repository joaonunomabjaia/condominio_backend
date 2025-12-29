package com.tres_m.repositories;

import com.tres_m.entity.Bank;
import com.tres_m.entity.BankBranch;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankBranchRepository extends JpaRepository<BankBranch, String> {

    Optional<BankBranch> findByBranchCode(String branchCode);

    Optional<BankBranch> findByBranchNameAndBank(String branchName, Bank bank);

    Optional<BankBranch> findByUuid(String bankBranchUuid);

    // ✅ NOVO
    List<BankBranch> findByBank(Bank bank);
}

