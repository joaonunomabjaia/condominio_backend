package com.tres_m.repositories;

import com.tres_m.entity.Property;
import com.tres_m.entity.PropertyLandlord;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyLandlordRepository extends JpaRepository<PropertyLandlord, String> {
    Optional<PropertyLandlord> findByUuid(String uuid);

    Page<PropertyLandlord> findByProperty(Property property, Pageable pageable);

    Optional<PropertyLandlord> findByUserUuidAndPropertyUuid(String userUuid, String propertyUuid);
    List<PropertyLandlord> findByProperty(Property property);

    @Query(
            value = """
            SELECT pl
            FROM PropertyLandlord pl
            JOIN pl.property p
            JOIN p.complex c
            WHERE pl.user.uuid = :userUuid
              AND c.uuid = :complexUuid
        """,
            countQuery = """
            SELECT COUNT(pl)
            FROM PropertyLandlord pl
            JOIN pl.property p
            JOIN p.complex c
            WHERE pl.user.uuid = :userUuid
              AND c.uuid = :complexUuid
        """
    )
    Page<PropertyLandlord> findByUserAndComplex(
            String userUuid,
            String complexUuid,
            Pageable pageable
    );


}
