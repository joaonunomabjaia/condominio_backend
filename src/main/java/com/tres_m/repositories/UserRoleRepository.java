package com.tres_m.repositories;

import com.tres_m.entity.User;
import com.tres_m.entity.UserRole;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.CrudRepository;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoleRepository extends CrudRepository<UserRole, String> {

    @Override
    List<UserRole> findAll();

    List<UserRole> findByUser(User user);

    Optional<UserRole> findByUuid(String uuid);
}
