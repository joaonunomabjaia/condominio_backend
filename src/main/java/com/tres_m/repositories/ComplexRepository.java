package com.tres_m.repositories;

import com.tres_m.entity.Complex;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplexRepository extends JpaRepository<Complex, String> {

    Optional<Complex> findByUuid(String uuid);

    @Query("SELECT c FROM Complex c WHERE c.uuid = :uuid AND c.status = 'ACTIVE'")
    Optional<Complex> findActiveByUuid(String uuid);

    @Query(
            value = "SELECT c FROM Complex c WHERE c.uuid IN :uuids AND c.status = 'ACTIVE'",
            countQuery = "SELECT COUNT(c) FROM Complex c WHERE c.uuid IN :uuids AND c.status = 'ACTIVE'"
    )
    Page<Complex> findActiveByUuidIn(List<String> uuids, Pageable pageable);


}

