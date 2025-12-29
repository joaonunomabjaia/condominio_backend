package com.tres_m.repositories;

import com.tres_m.entity.UserComplex;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.annotation.Query;

import java.util.List;

@Repository
public interface UserComplexRepository extends JpaRepository<UserComplex, String> {

    // Busca todos os UserComplexes de um user específico
    List<UserComplex> findByUserUuid(String userUuid);

    // Busca todos os UserComplexes de um complex específico
    List<UserComplex> findByComplexUuid(String complexUuid);

    @Query(
            value = """
        SELECT uc FROM UserComplex uc
        WHERE (:userUuid IS NULL OR uc.user.uuid = :userUuid)
          AND (:complexUuid IS NULL OR uc.complex.uuid = :complexUuid)
          AND (:userType IS NULL OR uc.userType = :userType)
    """,
            countQuery = """
        SELECT COUNT(uc) FROM UserComplex uc
        WHERE (:userUuid IS NULL OR uc.user.uuid = :userUuid)
          AND (:complexUuid IS NULL OR uc.complex.uuid = :complexUuid)
          AND (:userType IS NULL OR uc.userType = :userType)
    """
    )
    Page<UserComplex> findAllByFilters(@Nullable String userUuid, @Nullable String complexUuid, @Nullable String userType, Pageable pageable);

}

