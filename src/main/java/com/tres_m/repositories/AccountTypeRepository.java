package com.tres_m.repositories;

import com.tres_m.entity.AccountType;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface AccountTypeRepository extends JpaRepository<AccountType, String> {

    Optional<AccountType> findByAccountTypeDescription(String accountTypeDescription);
}
