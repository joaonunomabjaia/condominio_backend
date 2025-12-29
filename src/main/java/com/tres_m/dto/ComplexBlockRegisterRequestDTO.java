package com.tres_m.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class ComplexBlockRegisterRequestDTO {
    private String blockName;
    private Integer quantUnits;
    private String blockType; // HORIZONTAL/VERTICAL
    private String complexUuid;
    private String uuid;
}
