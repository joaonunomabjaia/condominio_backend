package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.ContributionStatusDTO;
import com.tres_m.entity.ContributionStatus;
import com.tres_m.entity.User;
import com.tres_m.repositories.ContributionStatusRepository;
import com.tres_m.util.DateUtils;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class ContributionStatusService extends BaseService {

    private final ContributionStatusRepository repository;

    public ContributionStatusService(ContributionStatusRepository repository) {
        this.repository = repository;
    }

    public List<ContributionStatusDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(ContributionStatusDTO::new)
                .collect(Collectors.toList());
    }

    public Page<ContributionStatusDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(ContributionStatusDTO::new);
    }

    public Optional<ContributionStatusDTO> findByUuid(String uuid) {
        return repository.findById(uuid)
                .map(ContributionStatusDTO::new);
    }

    @Transactional
    public ContributionStatusDTO addOrEdit(
            ContributionStatus entity,
            boolean isAdd,
            User loggedUser
    ) {

        if (!isAdd && entity.getUuid() == null) {
            throw new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "UUID é obrigatório para edição"
            );
        }

        // regra de unicidade
        repository.findByContributionDescription(entity.getContributionDescription())
                .ifPresent(existing -> {
                    if (isAdd || !existing.getUuid().equals(entity.getUuid())) {
                        throw new HttpStatusException(
                                HttpStatus.CONFLICT,
                                "Estado de contribuição já existe"
                        );
                    }
                });

        ContributionStatus savedOrUpdated;

        if (isAdd) {
            entity.setCreatedAt(DateUtils.getCurrentDate());
            entity.setCreatedBy(loggedUser.getUuid());
            savedOrUpdated = repository.save(entity);
        } else {
            entity.setUpdatedAt(DateUtils.getCurrentDate());
            entity.setUpdatedBy(loggedUser.getUuid());
            savedOrUpdated = repository.update(entity);
        }

        return new ContributionStatusDTO(savedOrUpdated);
    }

    @Transactional
    public void delete(String uuid) {
        ContributionStatus entity = repository.findById(uuid)
                .orElseThrow(() ->
                        new HttpStatusException(
                                HttpStatus.NOT_FOUND,
                                "Estado de contribuição não encontrado"
                        )
                );

        repository.delete(entity);
    }
}
