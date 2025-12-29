package com.tres_m.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.ComplexCode;
import com.tres_m.enums.InvitationRoleType;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class ComplexCodeDTO extends BaseEntityDTO {

    private String codeLink;
    private String roleType;
    private Boolean isUsed;
    private Boolean isUserRegistered = false;

    private ComplexDTO complex;
    private PropertyDTO property;
    private TenantDTO tenant;
    private UserDTO usedBy;
    private InvitationRoleType invitationRole;
    private String emailDestination;
    private String possibleUserUuid;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
    private Date expiryDate;

    @Creator
    public ComplexCodeDTO() {
    }

    public ComplexCodeDTO(ComplexCode complexCode) {
        super(complexCode);
        this.codeLink = complexCode.getCodeLink();
        this.isUsed = complexCode.getIsUsed();
        this.expiryDate = complexCode.getExpiryDate();
        this.roleType = complexCode.getRoleType().name();
        this.emailDestination = complexCode.getEmailDestination();

        if (complexCode.getComplex() != null) {
            this.complex = new ComplexDTO(complexCode.getComplex());
        }
        if (complexCode.getProperty() != null) {
            this.property = new PropertyDTO(complexCode.getProperty());
        }
        if (complexCode.getTenant() != null) {
            this.tenant = new TenantDTO(complexCode.getTenant());
        }
        if (complexCode.getUsedBy() != null) {
            this.usedBy = new UserDTO(complexCode.getUsedBy());
        }
    }

    public ComplexCode toEntity() {
        ComplexCode entity = new ComplexCode();
        entity.setUuid(this.getUuid());
        entity.setCodeLink(this.codeLink);
        entity.setIsUsed(this.isUsed);
        entity.setExpiryDate(this.expiryDate);

        return entity;
    }
}
