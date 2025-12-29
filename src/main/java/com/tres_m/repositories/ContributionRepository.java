package com.tres_m.repositories;

import com.tres_m.entity.Contribution;
import com.tres_m.entity.Complex;
import com.tres_m.entity.Property;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.util.Optional;

@Repository
public interface ContributionRepository extends JpaRepository<Contribution, String> {

    Optional<Contribution> findByUuid(String uuid);

    Optional<Contribution> findByContributionCode(String contributionCode);

    Page<Contribution> findByComplex(Complex complex, Pageable pageable);

    Page<Contribution> findByProperty(Property property, Pageable pageable);
}
