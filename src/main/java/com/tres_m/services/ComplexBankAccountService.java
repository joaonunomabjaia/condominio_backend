package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.ComplexBankAccountDTO;
import com.tres_m.entity.*;
import com.tres_m.repositories.*;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class ComplexBankAccountService extends BaseService {

    @Inject private ComplexBankAccountRepository repository;
    @Inject private ComplexRepository complexRepository;
    @Inject private BankRepository bankRepository;
    @Inject private BankBranchRepository bankBranchRepository;
    @Inject private AccountTypeRepository accountTypeRepository;

    public Page<ComplexBankAccountDTO> findByComplex(String complexUuid, Pageable pageable) {
        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));

        return repository.findByComplex(complex, pageable)
                .map(ComplexBankAccountDTO::new);
    }

    public List<ComplexBankAccountDTO> findByComplex(String complexUuid) {
        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));

        return repository.findByComplex(complex)
                .stream()
                .map(ComplexBankAccountDTO::new)
                .collect(Collectors.toList());
    }

    public ComplexBankAccountDTO findByUuid(String uuid) {
        return repository.findByUuid(uuid)
                .map(ComplexBankAccountDTO::new)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Conta bancária não encontrada"));
    }

    @Transactional
    public ComplexBankAccountDTO create(
            String complexUuid,
            String bankUuid,
            String bankBranchUuid,
            String accountTypeUuid,
            ComplexBankAccount entity
    ) {

        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));

        repository.findByAccountNumberAndComplex(entity.getAccountNumber(), complex)
                .ifPresent(acc -> {
                    throw new HttpStatusException(
                            HttpStatus.CONFLICT,
                            "Já existe uma conta com este número para o condomínio"
                    );
                });

        Bank bank = bankRepository.findByUuid(bankUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Banco não encontrado"));

        BankBranch branch = bankBranchRepository.findByUuid(bankBranchUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Agência não encontrada"));

        AccountType accountType = accountTypeRepository.findById(accountTypeUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Tipo de conta não encontrado"));

        entity.setComplex(complex);
        entity.setBank(bank);
        entity.setBankBranch(branch);
        entity.setAccountType(accountType);

        ComplexBankAccount saved = repository.save(entity);
        return new ComplexBankAccountDTO(saved);
    }

    @Transactional
    public ComplexBankAccountDTO update(String uuid, ComplexBankAccount updatedData) {
        ComplexBankAccount entity = repository.findByUuid(uuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Conta bancária não encontrada"));

        entity.setAccountName(updatedData.getAccountName());
        entity.setAccountNib(updatedData.getAccountNib());
        entity.setAvailableBalance(updatedData.getAvailableBalance());
        entity.setAccountableBalance(updatedData.getAccountableBalance());
        entity.setLastReconciliationDate(updatedData.getLastReconciliationDate());

        return new ComplexBankAccountDTO(repository.update(entity));
    }

    @Transactional
    public void delete(String uuid) {
        ComplexBankAccount entity = repository.findByUuid(uuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Conta bancária não encontrada"));

        repository.delete(entity);
    }
}
