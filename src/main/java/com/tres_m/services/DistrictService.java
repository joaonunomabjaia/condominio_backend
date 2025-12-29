package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.entity.District;
import com.tres_m.repositories.DistrictRepository;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import jakarta.inject.Singleton;

import java.util.Optional;

@Singleton
public class DistrictService extends BaseService {

    private final DistrictRepository districtRepository;

    public DistrictService(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    public Page<District> findAll(@Nullable Pageable pageable) {
        return districtRepository.findAll(pageable);
    }

    public Page<District> findByProvinceUuid(String provinceUuid, @Nullable Pageable pageable) {
        return districtRepository.findByProvinceUuid(provinceUuid, pageable);
    }

    public Page<District> searchByDescription(@Nullable String description, @Nullable Pageable pageable) {
        return districtRepository.searchByDescription(description, pageable);
    }

    public Optional<District> findByUuid(String uuid) {
        return districtRepository.findByUuid(uuid);
    }
}
