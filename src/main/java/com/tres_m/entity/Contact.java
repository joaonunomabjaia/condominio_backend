package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "contacts")
@Getter
@Setter
public class Contact extends BaseEntity { // contacto de emergencia por property

    @ManyToOne
    @JoinColumn(name = "property_uuid")
    private Property property;

    @ManyToOne
    @JoinColumn(name = "person_uuid")
    private Person person;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "contact_start_date")
    private Date contactStartDate;

    @Column(name = "contact_end_date")
    private Date contactEndDate;

    @Column(name = "contact_priority")
    private Integer contactPriority;

}
