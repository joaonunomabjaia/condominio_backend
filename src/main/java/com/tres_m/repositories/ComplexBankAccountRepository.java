package com.tres_m.repositories;

import com.tres_m.entity.Complex;
import com.tres_m.entity.ComplexBankAccount;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplexBankAccountRepository extends JpaRepository<ComplexBankAccount, String> {

    Optional<ComplexBankAccount> findByUuid(String uuid);

    Optional<ComplexBankAccount> findByAccountNumberAndComplex(String accountNumber, Complex complex);

    Page<ComplexBankAccount> findByComplex(Complex complex, Pageable pageable);

    List<ComplexBankAccount> findByComplex(Complex complex);
}
