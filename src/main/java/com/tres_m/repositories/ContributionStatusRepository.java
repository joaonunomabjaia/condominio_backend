package com.tres_m.repositories;

import com.tres_m.entity.ContributionStatus;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface ContributionStatusRepository extends JpaRepository<ContributionStatus, String> {

    Optional<ContributionStatus> findByUuid(String uuid);

    Optional<ContributionStatus> findByContributionDescription(String contributionDescription);
}
