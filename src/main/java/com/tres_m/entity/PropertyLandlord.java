package com.tres_m.entity;
import com.tres_m.base.BaseEntity;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "property_landlords")
@Getter
@Setter
public class PropertyLandlord extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_uuid", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "property_uuid", nullable = false)
    private Property property; // unidade em que e proprietario

    @Column(name = "is_resident")
    private Boolean isResident = false; // pode morar na própria unidade (Tenant sera criado com dados dele mesmo)

    @Column(name = "ownership_percentage")
    private Double ownershipPercentage; // Ha situacoes em que havera diversos donos da mesma property

//    data que entrou na casa

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "start_date")
    private Date startDate;

    // Data que deixou a casa

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "end_date")
    private Date endDate;

    @Column(name = "is_responsible", nullable = false)
    private Boolean isResponsible = false;

    @Override
    public String toString() {
        return "PropertyLandlord{" +
                "user=" + user +
                ", isResident=" + isResident +
                ", ownershipPercentage=" + ownershipPercentage +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}
