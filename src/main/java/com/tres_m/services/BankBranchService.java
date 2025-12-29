package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.BankBranchDTO;
import com.tres_m.entity.Bank;
import com.tres_m.entity.BankBranch;
import com.tres_m.entity.User;
import com.tres_m.repositories.BankBranchRepository;
import com.tres_m.util.DateUtils;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.http.HttpStatus;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class BankBranchService extends BaseService {

    @Inject
    private BankBranchRepository bankBranchRepository;

    public List<BankBranchDTO> findAll() {
        return bankBranchRepository.findAll().stream().map(BankBranchDTO::new).collect(Collectors.toList());
    }

    public Page<BankBranchDTO> findAll(Pageable pageable) {
        return bankBranchRepository.findAll(pageable).map(BankBranchDTO::new);
    }

    public Optional<BankBranchDTO> findByUuid(String uuid) {
        return bankBranchRepository.findById(uuid).map(BankBranchDTO::new);
    }

    public List<BankBranchDTO> findByBank(Bank bank) {
        return bankBranchRepository.findByBank(bank)
                .stream()
                .map(BankBranchDTO::new)
                .collect(Collectors.toList());
    }


    @Transactional
    public BankBranchDTO addOrEdit(
            BankBranch branch,
            boolean isAdd,
            User loggedUser
    ) {

        if (!isAdd && branch.getUuid() == null) {
            throw new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "UUID é obrigatório para edição"
            );
        }

        BankBranch savedOrUpdated;

        if (isAdd) {
            branch.setCreatedAt(DateUtils.getCurrentDate());
            branch.setCreatedBy(loggedUser.getUuid());
            savedOrUpdated = bankBranchRepository.save(branch);
        } else {
            branch.setUpdatedAt(DateUtils.getCurrentDate());
            branch.setUpdatedBy(loggedUser.getUuid());
            savedOrUpdated = bankBranchRepository.update(branch);
        }

        return new BankBranchDTO(savedOrUpdated);
    }

    @Transactional
    public void delete(String uuid) {
        BankBranch branch = bankBranchRepository.findById(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Agência não encontrada"));
        bankBranchRepository.delete(branch);
    }
}
