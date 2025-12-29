package com.tres_m.repositories;

import com.tres_m.entity.Bank;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface BankRepository extends JpaRepository<Bank, String> {
    Optional<Bank> findByBankCode(String bankCode);
    Optional<Bank> findByBankName(String bankName);

    Optional<Bank> findByUuid(String bankUuid);
}
