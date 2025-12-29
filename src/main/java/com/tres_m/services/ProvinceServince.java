package com.tres_m.services;


import com.tres_m.base.BaseService;
import com.tres_m.entity.Province;
import com.tres_m.repositories.ProvinceRepository;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import jakarta.inject.Singleton;

@Singleton
public class ProvinceServince extends BaseService {

    private final ProvinceRepository provinceRepository;

    public ProvinceServince(ProvinceRepository provinceRepository) {
        this.provinceRepository = provinceRepository;
    }

    public Page<Province> findAll(@Nullable Pageable pageable) {
        return provinceRepository.findAll(pageable);
    }

    public Page<Province> searchByDescription(@Nullable String description, @Nullable Pageable pageable) {
        return provinceRepository.searchByDescription(description, pageable);
    }
}
