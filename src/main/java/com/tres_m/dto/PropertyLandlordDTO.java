package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.PropertyLandlord;
import com.tres_m.entity.Property;
import com.tres_m.entity.User;
import com.tres_m.util.LifeCycleStatus;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class PropertyLandlordDTO extends BaseEntityDTO {

    private UserDTO user;
    private PropertyDTO property;
    private Boolean isResident;
    private Double ownershipPercentage;

    public PropertyLandlordDTO() {}

    public PropertyLandlordDTO(PropertyLandlord landlord) {
        super(landlord);
        this.isResident = landlord.getIsResident();
        this.ownershipPercentage = landlord.getOwnershipPercentage();

        if (landlord.getUser() != null) {
            this.user = new UserDTO(landlord.getUser());
        }

        if (landlord.getProperty() != null) {
            this.property = new PropertyDTO(landlord.getProperty());
        }
    }

    @Override
    public BaseEntity toEntity() {
        PropertyLandlord entity = new PropertyLandlord();

        entity.setUuid(getUuid());
        entity.setIsResident(getIsResident());
        entity.setOwnershipPercentage(getOwnershipPercentage());

        // 🔹 Para evitar SELECTs desnecessários no Hibernate, só criamos "proxies" com UUID
        if (getUser() != null && getUser().getUuid() != null) {
            User userRef = new User();
            userRef.setUuid(getUser().getUuid());
            entity.setUser(userRef);
        }

        if (getProperty() != null && getProperty().getUuid() != null) {
            Property propertyRef = new Property();
            propertyRef.setUuid(getProperty().getUuid());
            entity.setProperty(propertyRef);
        }

        // 🔹 Metadados de auditoria e ciclo de vida
        entity.setCreatedAt(getCreatedAt());
        entity.setCreatedBy(getCreatedBy());
        entity.setUpdatedAt(getUpdatedAt());
        entity.setUpdatedBy(getUpdatedBy());

        return entity;
    }
}
