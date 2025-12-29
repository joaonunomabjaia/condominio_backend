package com.tres_m.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class ChangeTenatRequestDTO {
    private String propertyUuid;
    private String tenantUuid;
}
