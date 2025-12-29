package com.tres_m.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.*;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantDTO extends BaseEntityDTO {

    private PropertyDTO property;
    private PropertyLandlordDTO landlord;
    private TenantDTO tenantResponsable;
    private PersonDTO person;
    private Boolean isResponsible;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
    private Date endDate;

    public TenantDTO() {}

    public TenantDTO(Tenant tenant) {
        super(tenant);
        this.isResponsible = tenant.getIsResponsible();
        this.startDate = tenant.getStartDate();
        this.endDate = tenant.getEndDate();

        if (tenant.getProperty() != null) {
            this.property = new PropertyDTO(tenant.getProperty());
        }

        if (tenant.getLandlord() != null) {
            this.landlord = new PropertyLandlordDTO(tenant.getLandlord());
        }

        // 🔹 Evitar loop infinito na recursão de Tenant -> TenantResponsable -> Tenant
        if (tenant.getTenantResponsable() != null) {
            Tenant responsable = tenant.getTenantResponsable();
            TenantDTO respDTO = new TenantDTO();
            respDTO.setUuid(responsable.getUuid());
            respDTO.setIsResponsible(responsable.getIsResponsible());
            this.tenantResponsable = respDTO;
        }

        if (tenant.getPerson() != null) {
            this.person = new PersonDTO(tenant.getPerson());
        }
    }

    @Override
    public BaseEntity toEntity() {
        Tenant entity = new Tenant();
        entity.setUuid(this.getUuid());
        entity.setIsResponsible(this.isResponsible);
        entity.setStartDate(this.startDate);
        entity.setEndDate(this.endDate);

        // 🔹 Evita SELECTs desnecessários: cria proxies só com UUID
        if (this.property != null && this.property.getUuid() != null) {
            Property propertyRef = new Property();
            propertyRef.setUuid(this.property.getUuid());
            entity.setProperty(propertyRef);
        }

        if (this.landlord != null && this.landlord.getUuid() != null) {
            PropertyLandlord landlordRef = new PropertyLandlord();
            landlordRef.setUuid(this.landlord.getUuid());
            entity.setLandlord(landlordRef);
        }

        if (this.tenantResponsable != null && this.tenantResponsable.getUuid() != null) {
            Tenant responsableRef = new Tenant();
            responsableRef.setUuid(this.tenantResponsable.getUuid());
            entity.setTenantResponsable(responsableRef);
        }

        if (this.person != null && this.person.getUuid() != null) {
            Person personRef = new Person();
            personRef.setUuid(this.person.getUuid());
            entity.setPerson(personRef);
        }

        // 🔹 Metadados de auditoria herdados
        entity.setCreatedAt(getCreatedAt());
        entity.setCreatedBy(getCreatedBy());
        entity.setUpdatedAt(getUpdatedAt());
        entity.setUpdatedBy(getUpdatedBy());

        return entity;
    }
}
