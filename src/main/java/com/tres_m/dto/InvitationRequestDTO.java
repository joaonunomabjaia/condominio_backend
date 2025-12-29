package com.tres_m.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class InvitationRequestDTO {
    private String code;
    private String complexUuid;
    private String propertyUuid;
    private String emailDestination;
    private String roleName;
    private boolean isLink = true;
}
