package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import com.tres_m.enums.InvitationRoleType;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "complex_codes")
@Getter
@Setter
public class ComplexCode extends BaseEntity {

    @Column(name = "code_link", length = 50, nullable = false, unique = true)
    private String codeLink;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complex_uuid", nullable = false)
    private Complex complex; //

    @Column(name = "is_used")
    private Boolean isUsed = false;

    @Column(name = "role_type")
    @Enumerated(EnumType.STRING)
    private InvitationRoleType roleType; // "COMPLEX_ADMIN" ou "PROPERTY_LANDLORD" ou "TENANT" ou "WORKER"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_uuid")
    private Property property; // apenas se role = PROPERTY_LANDLORD

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_uuid")
    private Tenant tenant; // apenas se role = PROPERTY_LANDLORD


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "expiry_date")
    private Date expiryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "used_by")
    private User usedBy; // quem usou o código

    @Column(name = "email_destination")
    private String emailDestination;

    @Override
    public String toString() {
        return "ComplexCode{" +
                "codeLink='" + codeLink + '\'' +
                ", complexUuid=" + (complex != null ? complex.getUuid() : "null") +
                ", isUsed=" + isUsed +
                ", roleType=" + roleType +
                ", propertyUuid=" + (property != null ? property.getUuid() : "null") +
                ", tenantUuid=" + (tenant != null ? tenant.getUuid() : "null") +
                ", expiryDate=" + expiryDate +
                ", usedByUuid=" + (usedBy != null ? usedBy.getUuid() : "null") +
                ", emailDestination='" + emailDestination + '\'' +
                '}';
    }

}

