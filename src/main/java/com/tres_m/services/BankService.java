package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.BankDTO;
import com.tres_m.entity.Bank;
import com.tres_m.entity.User;
import com.tres_m.repositories.BankRepository;
import com.tres_m.util.DateUtils;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class BankService extends BaseService {

    @Inject
    private BankRepository bankRepository;

    public List<BankDTO> findAll() {
        return bankRepository.findAll().stream().map(BankDTO::new).collect(Collectors.toList());
    }

    public Page<BankDTO> findAll(Pageable pageable) {
        return bankRepository.findAll(pageable).map(BankDTO::new);
    }

    public Optional<BankDTO> findByUuid(String uuid) {
        return bankRepository.findById(uuid).map(BankDTO::new);
    }

    public Optional<Bank> findByUuid1(String uuid) {
        return bankRepository.findById(uuid);
    }

    @Transactional
    public BankDTO addOrEdit(Bank bank, boolean isAdd, User loggedUser) {
        if (!isAdd && bank.getUuid() == null) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID é obrigatório para edição");
        }


        Bank savedOrUpdated;

        if (isAdd){
            bank.setCreatedAt(DateUtils.getCurrentDate());
            bank.setCreatedBy(loggedUser.getUuid());
            savedOrUpdated = bankRepository.save(bank);
        } else {
            bank.setUpdatedAt(DateUtils.getCurrentDate());
            bank.setUpdatedBy(loggedUser.getUuid());
            savedOrUpdated = bankRepository.update(bank);
        }
        return new BankDTO(savedOrUpdated);
    }

    @Transactional
    public void delete(String uuid) {
        Bank bank = bankRepository.findById(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Banco não encontrado"));
        bankRepository.delete(bank);
    }
}
