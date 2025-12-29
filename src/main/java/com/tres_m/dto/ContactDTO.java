package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Contact;
import com.tres_m.util.LifeCycleStatus;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class ContactDTO extends BaseEntityDTO {

    private PropertyDTO property;
    private PersonDTO person;
    private String contactName;
    private Boolean isActive;
    private Date contactStartDate;
    private Date contactEndDate;
    private Integer contactPriority;

    @Creator
    public ContactDTO() {}

    public ContactDTO(Contact contact) {
        super(contact);
        this.contactName = contact.getContactName();
        this.isActive = contact.getIsActive();
        this.contactStartDate = contact.getContactStartDate();
        this.contactEndDate = contact.getContactEndDate();
        this.contactPriority = contact.getContactPriority();

        if (contact.getProperty() != null) {
            this.property = new PropertyDTO(contact.getProperty());
        }

        if (contact.getPerson() != null) {
            this.person = new PersonDTO(contact.getPerson());
        }
    }

    @Override
    public BaseEntity toEntity() {
        Contact entity = new Contact();

        entity.setUuid(getUuid());
        entity.setContactName(getContactName());
        entity.setIsActive(getIsActive());
        entity.setContactStartDate(getContactStartDate());
        entity.setContactEndDate(getContactEndDate());
        entity.setContactPriority(getContactPriority());

        if (getProperty() != null) {
            entity.setProperty(getProperty().toEntity());
        }

        if (getPerson() != null) {
//            entity.setPerson(getPerson().toEntity());
        }

        // herança de BaseEntityDTO → BaseEntity
        entity.setCreatedAt(getCreatedAt());
        entity.setCreatedBy(getCreatedBy());
        entity.setUpdatedAt(getUpdatedAt());
        entity.setUpdatedBy(getUpdatedBy());

        return entity;
    }
}
