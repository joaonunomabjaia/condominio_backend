package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.AccountTypeDTO;
import com.tres_m.entity.AccountType;
import com.tres_m.entity.User;
import com.tres_m.repositories.AccountTypeRepository;
import com.tres_m.util.DateUtils;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class AccountTypeService extends BaseService {

    @Inject
    private AccountTypeRepository accountTypeRepository;

    public List<AccountTypeDTO> findAll() {
        return accountTypeRepository.findAll()
                .stream()
                .map(AccountTypeDTO::new)
                .collect(Collectors.toList());
    }

    public Page<AccountTypeDTO> findAll(Pageable pageable) {
        return accountTypeRepository.findAll(pageable)
                .map(AccountTypeDTO::new);
    }

    public Optional<AccountTypeDTO> findByUuid(String uuid) {
        return accountTypeRepository.findById(uuid)
                .map(AccountTypeDTO::new);
    }

    @Transactional
    public AccountTypeDTO addOrEdit(AccountType entity, boolean isAdd, User loggedUser) {

        if (!isAdd && entity.getUuid() == null) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID é obrigatório para edição");
        }

        // regra de unicidade
        accountTypeRepository.findByAccountTypeDescription(entity.getAccountTypeDescription())
                .ifPresent(existing -> {
                    if (isAdd || !existing.getUuid().equals(entity.getUuid())) {
                        throw new HttpStatusException(
                                HttpStatus.CONFLICT,
                                "Tipo de conta já existe"
                        );
                    }
                });

        AccountType savedorUpdated;

        if (isAdd) {
            entity.setCreatedAt(DateUtils.getCurrentDate());
            entity.setCreatedBy(loggedUser.getUuid());
            savedorUpdated = accountTypeRepository.save(entity);
        } else {
            entity.setUpdatedAt(DateUtils.getCurrentDate());
            entity.setUpdatedBy(loggedUser.getUuid());
            savedorUpdated = accountTypeRepository.update(entity);
        }
        return new AccountTypeDTO(savedorUpdated);
    }


    @Transactional
    public void delete(String uuid) {
        AccountType entity = accountTypeRepository.findById(uuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Tipo de conta não encontrado")
                );

        accountTypeRepository.delete(entity);
    }
}
