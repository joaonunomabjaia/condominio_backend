package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.District;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class DistrictDTO extends BaseEntityDTO {
    private Long id;
    private String uuid;
    private String code;
    private String description;
    private ProvinceDTO province;

    public DistrictDTO() {}

    public DistrictDTO(District district) {
        super(district);
        this.uuid = district.getUuid();
        this.code = district.getCode();
        this.description = district.getDescription();
        this.province = district.getProvince() != null ? new ProvinceDTO(district.getProvince()) : null;
    }

    @Override
    public BaseEntity toEntity() {
        return null;
    }
}
