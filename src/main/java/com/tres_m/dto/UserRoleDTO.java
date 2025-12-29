package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.UserRole;
import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class UserRoleDTO extends BaseEntityDTO {

    private UserDTO user;
    private RoleDTO role;

    public UserRoleDTO(UserRole entity) {
        super(entity);
        if (entity.getUser() != null) {
            this.user = new UserDTO(entity.getUser());
        }
        if (entity.getRole() != null) {
            this.role = new RoleDTO(entity.getRole());
        }
    }

    @Override
    public BaseEntity toEntity() {
        return null;
    }
}

