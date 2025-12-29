package com.tres_m.services;

import com.tres_m.dto.UserComplexDTO;
import com.tres_m.entity.UserComplex;
import com.tres_m.repositories.UserComplexRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import jakarta.inject.Singleton;

import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class UserComplexService {

    private final UserComplexRepository userComplexRepository;

    public UserComplexService(UserComplexRepository userComplexRepository) {
        this.userComplexRepository = userComplexRepository;
    }

    /**
     * Retorna todos os UserComplexes com filtros opcionais e paginados
     */
    public Page<UserComplexDTO> getAll(String userUuid, String complexUuid, String userType, Pageable pageable) {
        Page<UserComplex> page = userComplexRepository.findAllByFilters(
                userUuid.isEmpty() ? null : userUuid,
                complexUuid.isEmpty() ? null : complexUuid,
                userType.isEmpty() ? null : userType,
                pageable
        );

        return page.map(UserComplexDTO::new);
    }

    /**
     * Retorna UserComplex por UUID
     */
    public UserComplexDTO getById(String uuid) {
        Optional<UserComplex> userComplex = userComplexRepository.findById(uuid);
        return userComplex.map(UserComplexDTO::new).orElse(null);
    }

    /**
     * Cria novo UserComplex
     */
    public UserComplexDTO create(UserComplex userComplex) {
        UserComplex saved = userComplexRepository.save(userComplex);
        return new UserComplexDTO(saved);
    }

    /**
     * Atualiza um UserComplex existente
     */
//    public UserComplexDTO update(UserComplexDTO dto) {
//        UserComplex entity = dto.toEntity();
//        UserComplex updated = userComplexRepository.update(entity);
//        return new UserComplexDTO(updated);
//    }

    /**
     * Apaga UserComplex por UUID
     */
    public void delete(String uuid) {
        userComplexRepository.deleteById(uuid);
    }

    /**
     * Retorna os Complexes de um User específico (mantido para compatibilidade)
     */
    public java.util.List<com.tres_m.dto.ComplexDTO> getComplexesByUser(String userUuid) {
        return userComplexRepository.findByUserUuid(userUuid)
                .stream()
                .map(UserComplex::getComplex)
                .map(com.tres_m.dto.ComplexDTO::new)
                .collect(Collectors.toList());
    }
}
