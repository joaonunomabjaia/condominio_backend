package com.tres_m.repositories;

import com.tres_m.entity.Complex;
import com.tres_m.entity.ComplexCode;
import com.tres_m.enums.InvitationRoleType;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplexCodeRepository extends JpaRepository<ComplexCode, String> {

    Optional<ComplexCode> findByUuid(String uuid);

    // Fetch necessário para evitar LazyInitializationException
    @Query("SELECT cc FROM ComplexCode cc " +
            "LEFT JOIN FETCH cc.complex " +
            "LEFT JOIN FETCH cc.property " +
            "LEFT JOIN FETCH cc.tenant " +
            "LEFT JOIN FETCH cc.usedBy " +
            "WHERE cc.codeLink = :codeLink")
    Optional<ComplexCode> findByCodeLink(String codeLink);

    @Query(
            value = "SELECT cc FROM ComplexCode cc " +
                    "LEFT JOIN FETCH cc.complex " +
                    "LEFT JOIN FETCH cc.property " +
                    "LEFT JOIN FETCH cc.tenant " +
                    "LEFT JOIN FETCH cc.usedBy " +
                    "WHERE cc.createdBy = :userUuid",
            countQuery = "SELECT COUNT(cc) FROM ComplexCode cc WHERE cc.createdBy = :userUuid"
    )
    Page<ComplexCode> findByCreatedBy(String userUuid, Pageable pageable);


    @Query("SELECT cc FROM ComplexCode cc LEFT JOIN FETCH cc.complex WHERE cc.complex = :complex")
    List<ComplexCode> findByComplex(Complex complex);

    Optional<ComplexCode> findByCodeLinkAndIsUsed(String code, Boolean isUsed);

    Iterable<ComplexCode> findByComplexUuid(String complexUuid);

    Iterable<ComplexCode> findByComplexUuidAndRoleType(String complexUuid, InvitationRoleType roleType);
}