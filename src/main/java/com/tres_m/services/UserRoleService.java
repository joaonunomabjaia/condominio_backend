package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.entity.UserRole;
import com.tres_m.repositories.UserRoleRepository;
import com.tres_m.util.DateUtils;
import com.tres_m.util.LifeCycleStatus;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Pageable;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@Singleton
public class UserRoleService extends BaseService {

    private final UserRoleRepository userRoleRepository;

    public UserRoleService(UserRoleRepository userRoleRepository) {
        this.userRoleRepository = userRoleRepository;
    }

    public List<UserRole> findAll(@Nullable Pageable pageable) {
        return userRoleRepository.findAll();
    }

    public Optional<UserRole> findByUuid(String uuid) {
        return userRoleRepository.findByUuid(uuid);
    }

    @Transactional
    public UserRole create(UserRole userRole) {
        userRole.setCreatedAt(DateUtils.getCurrentDate());
        userRole.setCreatedBy(userRole.getUser().getUuid());
        return userRoleRepository.save(userRole);
    }

    @Transactional
    public UserRole update(UserRole userRole) {
        Optional<UserRole> existing = userRoleRepository.findByUuid(userRole.getUuid());
        if (existing.isEmpty()) {
            throw new RuntimeException("UserServiceRole not found");
        }

        UserRole toUpdate = existing.get();
        toUpdate.setUser(userRole.getUser());
        toUpdate.setRole(userRole.getRole());
        toUpdate.setUpdatedAt(DateUtils.getCurrentDate());
        toUpdate.setUpdatedBy(userRole.getUpdatedBy());

        return userRoleRepository.update(toUpdate);
    }

    @Transactional
    public void delete(String uuid) {
        Optional<UserRole> existing = userRoleRepository.findByUuid(uuid);
        existing.ifPresent(userRoleRepository::delete);
    }
}
