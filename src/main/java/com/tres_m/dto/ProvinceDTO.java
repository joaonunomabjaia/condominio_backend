package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Province;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable // Permite a serialização e desserialização no Micronaut
public class ProvinceDTO extends BaseEntityDTO {
    public String uuid;
    public String code;
    public String description;

    public ProvinceDTO() {}

    public ProvinceDTO(Province province) {
        super(province);
        this.uuid = province.getUuid();
        this.code = province.getCode();
        this.description = province.getDescription();
    }

    @Override
    public BaseEntity toEntity() {
        return null;
    }

}
