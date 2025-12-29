package com.tres_m.services;

import com.tres_m.entity.*;
import com.tres_m.repositories.*;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.UUID;

@Singleton
public class ContributionService {

    private final ContributionRepository repository;
    private final ComplexRepository complexRepository;
    private final PropertyRepository propertyRepository;
    private final ContributionStatusRepository statusRepository;
    private final ComplexBankAccountRepository accountRepository;

    public ContributionService(
            ContributionRepository repository,
            ComplexRepository complexRepository,
            PropertyRepository propertyRepository,
            ContributionStatusRepository statusRepository,
            ComplexBankAccountRepository accountRepository
    ) {
        this.repository = repository;
        this.complexRepository = complexRepository;
        this.propertyRepository = propertyRepository;
        this.statusRepository = statusRepository;
        this.accountRepository = accountRepository;
    }

    public Page<Contribution> findByComplex(String complexUuid, Pageable pageable) {
        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));

        return repository.findByComplex(complex, pageable);
    }

    @Transactional
    public Contribution create(
            String complexUuid,
            String propertyUuid,
            String statusUuid,
            String payToAccountUuid,
            Contribution entity
    ) {

        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));

        Property property = propertyRepository.findByUuid(propertyUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada"));

        ContributionStatus status = statusRepository.findByUuid(statusUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Estado inválido"));

        entity.setComplex(complex);
        entity.setProperty(property);
        entity.setContributionStatus(status);

        if (payToAccountUuid != null) {
            entity.setPayToAccount(
                    accountRepository.findByUuid(payToAccountUuid)
                            .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Conta inválida"))
            );
        }

        entity.setContributionCode(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        entity.setRequestDate(new Date());
        entity.setPaidAmount(0.0);
        entity.setBalance(entity.getDebitAmount());

        return repository.save(entity);
    }
}
