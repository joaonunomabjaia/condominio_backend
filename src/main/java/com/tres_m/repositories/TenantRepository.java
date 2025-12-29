package com.tres_m.repositories;

import com.tres_m.entity.Property;
import com.tres_m.entity.Tenant;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {
    Optional<Tenant> findByUuid(String uuid);

    Page<Tenant> findByProperty(Property property, Pageable pageable);

    List<Tenant> findByProperty(Property property);

    @Query(
            value = """
            SELECT t
            FROM Tenant t
            JOIN t.property p
            JOIN p.complex c
            WHERE c.uuid = :complexUuid
              AND t.person.uuid = :personUuid
        """,
            countQuery = """
            SELECT COUNT(t)
            FROM Tenant t
            JOIN t.property p
            JOIN p.complex c
            WHERE c.uuid = :complexUuid
              AND t.person.uuid = :personUuid
        """
    )
    Page<Tenant> findByPersonAndComplex(String complexUuid, String personUuid, Pageable pageable);



}
