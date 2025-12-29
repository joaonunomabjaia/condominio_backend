package com.tres_m.repositories;

import com.tres_m.entity.Province;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

@Repository
public interface ProvinceRepository extends JpaRepository<Province, String> {
    
    Page<Province> findAll(Pageable pageable);

    Page<Province> searchByDescription(@Nullable String description, @Nullable Pageable pageable);
}
