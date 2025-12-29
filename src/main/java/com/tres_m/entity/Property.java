package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import com.tres_m.enums.PropertyType;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "properties",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"complex_uuid", "property_id"})
        }
)
@Getter
@Setter
@Serdeable
public class Property extends BaseEntity {

    @Column(name = "property_id", nullable = false)
    private Integer propertyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", length = 20, nullable = false)
    private PropertyType propertyType = PropertyType.CASA;

    @Column(name = "property_name", length = 255, nullable = false)
    private String propertyName;

    @Column(name = "property_short_name", length = 50, nullable = false)
    private String propertyShortName;

    @Column(name = "accountable_balance", precision = 12, scale = 2)
    private BigDecimal accountableBalance = BigDecimal.ZERO;

    @Column(name = "available_balance", precision = 12, scale = 2)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "complex_uuid", nullable = false)
    private Complex complex;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "block_uuid", nullable = false)
    private ComplexBlock block;

    // ────────────── NOVOS CAMPOS ──────────────
    @Column(name = "has_owner", nullable = false)
    private Boolean hasOwner = false;

    @Column(name = "has_tenant", nullable = false)
    private Boolean hasTenant = false;

    @Column(name = "owner_uuid", length = 36)
    private String ownerUuid;

    @Column(name = "tenant_uuid", length = 36)
    private String tenantUuid;

    @Column(name = "tenant_name", length = 150)
    private String tenantName;


    @Override
    public String toString() {
        return "Property{" +
                "uuid='" + getUuid() + '\'' +
                ", propertyId=" + propertyId +
                ", type=" + propertyType +
                ", name='" + propertyName + '\'' +
                ", propertyShortName='" + propertyShortName + '\'' +
                ", block=" + (block != null ? block.getBlockName() : "null") +
                ", complex=" + (complex != null ? complex.getComplexName() : "null") +
                ", hasOwner=" + hasOwner +
                ", hasTenant=" + hasTenant +
                ", ownerUuid=" + ownerUuid +
                ", tenantUuid=" + tenantUuid +
                '}';
    }
}
