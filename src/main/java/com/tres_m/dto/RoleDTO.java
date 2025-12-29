package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Role;
import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class RoleDTO extends BaseEntityDTO {

    private String uuid;
    private String name;
    private String description;

    public RoleDTO() {}

    public RoleDTO(Role role) {
        this.uuid = role.getUuid();
        this.name = role.getName();
        this.description = role.getDescription();
    }

    @Override
    public BaseEntity toEntity() {
        return null;
    }
}
