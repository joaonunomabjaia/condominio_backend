package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "tenants")
@Getter
@Setter
public class Tenant extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "property_uuid", nullable = false)
    private Property property; // Unidade onde reside

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "landlord_uuid")
    private PropertyLandlord landlord; // Dono da property conhece seus tenants (So os responsables)

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tenant_Responsable_uuid")
    private Tenant tenantResponsable; // Tenant responsável deste tenant

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "person_uuid", nullable = false)
    private Person person;

    @Column(name = "is_responsible")
    private Boolean isResponsible = false; // Ele e' ou nao responsavel da property?


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "start_date")
    private Date startDate;


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "end_date")
    private Date endDate;

    @Override
    public String toString() {
        return "Tenant{" +
                "property=" + property +
                ", landlord=" + landlord +
                ", tenantResponsable=" + tenantResponsable +
                ", person=" + person +
                ", isResponsible=" + isResponsible +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}

