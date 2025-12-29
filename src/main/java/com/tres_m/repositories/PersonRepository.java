package com.tres_m.repositories;

import com.tres_m.entity.Person;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, String> {

    Optional<Person> findByUuid(String uuid);

    Optional<Person> findByPhone(String phone);

    Optional<Person> findByFirstNameAndLastNameAndBirthdate(String firstName, String lastName, java.util.Date birthdate);

}
