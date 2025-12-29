package com.tres_m.repositories;

import com.tres_m.entity.Complex;
import com.tres_m.entity.ComplexBlock;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplexBlockRepository extends JpaRepository<ComplexBlock, String> {

    Optional<ComplexBlock> findByUuid(String uuid);

    @Query("SELECT cb FROM ComplexBlock cb LEFT JOIN FETCH cb.complex WHERE cb.complex = :complex")
    List<ComplexBlock> findByComplex(Complex complex);

    @Query(
            value = "SELECT cb FROM ComplexBlock cb LEFT JOIN FETCH cb.complex WHERE cb.complex = :complex",
            countQuery = "SELECT COUNT(cb) FROM ComplexBlock cb WHERE cb.complex = :complex"
    )
    Page<ComplexBlock> findByComplex(Complex complex, Pageable pageable);

    @Query("SELECT cb FROM ComplexBlock cb WHERE cb.complex.uuid = :complexUuid AND cb.blockName = :blockName")
    Optional<ComplexBlock> findByComplexUuidAndBlockName(String complexUuid, String blockName);
}
