package com.tres_m.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Serdeable
public class PropertyRegisterDTO {
    private String propertyName;
    private String propertyShortName;

    private BigDecimal accountableBalance;
    private BigDecimal availableBalance;

    private String complexUuid;
    private String propertyType;
    private String blockUuid;
}
