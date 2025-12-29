package com.tres_m.repositories;

import com.tres_m.entity.User;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.CrudRepository;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, String> {

    @Override
    List<User> findAll();

    Optional<User> findByUuid(@NotNull String uuid);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);
}

