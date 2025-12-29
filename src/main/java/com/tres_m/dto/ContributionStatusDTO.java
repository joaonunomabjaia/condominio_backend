package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.ContributionStatus;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class ContributionStatusDTO extends BaseEntityDTO {

    private String contributionDescription;

    @Creator
    public ContributionStatusDTO() {}

    public ContributionStatusDTO(ContributionStatus entity) {
        super(entity);
        this.contributionDescription = entity.getContributionDescription();
    }

    public ContributionStatus toEntity() {
        ContributionStatus entity = new ContributionStatus();
        entity.setUuid(getUuid());
        entity.setContributionDescription(contributionDescription);
        return entity;
    }
}
