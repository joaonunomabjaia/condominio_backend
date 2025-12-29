package com.tres_m.repositories;

import com.tres_m.entity.District;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository<District, String> {
    
    Page<District> findAll(@Nullable Pageable pageable);

    Page<District> findByProvinceUuid(String provinceUuid, @Nullable Pageable pageable);

    Page<District> searchByDescription(@Nullable String description, @Nullable Pageable pageable);

    Optional<District> findByUuid(String uuid);
}
