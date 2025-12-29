package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.ComplexBlockDTO;
import com.tres_m.dto.ComplexBlockRegisterRequestDTO;
import com.tres_m.entity.Complex;
import com.tres_m.entity.ComplexBlock;
import com.tres_m.entity.User;
import com.tres_m.enums.BlockType;
import com.tres_m.repositories.ComplexBlockRepository;
import com.tres_m.util.DateUtils;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.Optional;

@Singleton
public class ComplexBlockService extends BaseService {

    private final ComplexBlockRepository repository;

    public ComplexBlockService(ComplexBlockRepository repository) {
        this.repository = repository;
    }

    public Page<ComplexBlock> findByComplex(Complex complex, Pageable pageable) {
        return repository.findByComplex(complex, pageable);
    }

    public Optional<ComplexBlock> findByUuid(String uuid) {
        return repository.findByUuid(uuid);
    }

    @Transactional
    public ComplexBlock create(ComplexBlock block, Complex complex, User user) {

        // Garantir que não existam blocos repetidos com o mesmo nome no mesmo Complex
        repository.findByComplexUuidAndBlockName(complex.getUuid(), block.getBlockName())
                .ifPresent(b -> {
                    throw new HttpStatusException(HttpStatus.CONFLICT,
                            "Já existe um bloco com este nome neste complexo.");
                });
        block.setComplex(complex);

        block.setBlockStatus("ACTIVE");
        block.setCreatedAt(DateUtils.getCurrentDate());
        block.setCreatedBy(user.getUuid());

        return repository.save(block);
    }

//    @Transactional
//    public ComplexBlock update(ComplexBlockDTO dto, User user) {
//        ComplexBlock block = repository.findByUuid(dto.getUuid())
//                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Bloco não encontrado"));
//
//        // Nome duplicado? Verificar
//        repository.findByComplexUuidAndBlockName(block.getComplex().getUuid(), dto.getBlockName())
//                .ifPresent(existing -> {
//                    if (!existing.getUuid().equals(dto.getUuid())) {
//                        throw new HttpStatusException(HttpStatus.CONFLICT,
//                                "Já existe outro bloco com este nome neste complexo.");
//                    }
//                });
//
//        block.setBlockName(dto.getBlockName());
//        block.setQuantUnits(dto.getQuantUnits());
//        block.setBlockType(dto.getBlockType());
//        block.setBlockStatus(dto.getBlockStatus());
//
//        block.setUpdatedAt(DateUtils.getCurrentDate());
//        block.setUpdatedBy(user.getUuid());
//
//        return repository.update(block);
//    }

    @Transactional
    public void delete(String uuid) {
        ComplexBlock block = repository.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Bloco não encontrado"));

        repository.delete(block);
    }
}
