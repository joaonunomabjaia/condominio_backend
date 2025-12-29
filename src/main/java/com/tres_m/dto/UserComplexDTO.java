package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.UserComplex;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class UserComplexDTO extends BaseEntityDTO {

    private UserDTO user;
    private ComplexDTO complex;
    private String userType;

    private boolean isComplexAdministrator = false;
    private boolean isPropertyAdministrator = false;

    public UserComplexDTO() {}

    @Override
    public BaseEntity toEntity() {
        return null;
    }

    public UserComplexDTO(UserComplex entity) {
        super(entity);

        this.userType = entity.getUserType();
        this.isComplexAdministrator = entity.isComplexAdministrator();
        this.isPropertyAdministrator = entity.isPropertyAdministrator();

        if (entity.getUser() != null) {
            this.user = new UserDTO(entity.getUser());
        }

        if (entity.getComplex() != null) {
            this.complex = new ComplexDTO(entity.getComplex());
        }
    }
}
