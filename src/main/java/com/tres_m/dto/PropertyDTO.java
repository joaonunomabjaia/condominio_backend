package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Property;
import com.tres_m.enums.PropertyType;
import com.tres_m.util.LifeCycleStatus;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Serdeable
public class PropertyDTO extends BaseEntityDTO {

    private Integer propertyId;
    private String propertyName;
    private String propertyShortName;
//    private PropertyType propertyType;
    private BigDecimal accountableBalance;
    private BigDecimal availableBalance;
    private ComplexDTO complex;
    private ComplexBlockDTO block;

    private Boolean hasOwner;
    private Boolean hasTenant;
    private String ownerUuid;
    private String tenantUuid;

    private String tenantName;

    public PropertyDTO(Property property) {
        super(property);
        this.propertyId = property.getPropertyId();
        this.propertyName = property.getPropertyName();
        this.propertyShortName = property.getPropertyShortName();
//        this.propertyType = property.getPropertyType();
        this.accountableBalance = property.getAccountableBalance();
        this.availableBalance = property.getAvailableBalance();

        this.hasOwner = property.getHasOwner();
        this.hasTenant = property.getHasTenant();
        this.ownerUuid = property.getOwnerUuid();
        this.tenantUuid = property.getTenantUuid();

        this.tenantName = property.getTenantName();

        if (property.getComplex() != null) {
            this.complex = new ComplexDTO(property.getComplex());
        }

        if (property.getBlock() != null) {
            this.block = new ComplexBlockDTO(property.getBlock());
        }
    }

    public Property toEntity() {
        Property entity = new Property();
        entity.setUuid(getUuid());
        entity.setPropertyId(getPropertyId());
        entity.setPropertyName(getPropertyName());
        entity.setPropertyShortName(getPropertyShortName());
//        entity.setPropertyType(getPropertyType());
        entity.setAccountableBalance(getAccountableBalance());
        entity.setAvailableBalance(getAvailableBalance());

        if (getComplex() != null) {
            entity.setComplex(getComplex().toEntity());
        }

        entity.setCreatedAt(getCreatedAt());
        entity.setCreatedBy(getCreatedBy());
        entity.setUpdatedAt(getUpdatedAt());
        entity.setUpdatedBy(getUpdatedBy());

        return entity;
    }
}
