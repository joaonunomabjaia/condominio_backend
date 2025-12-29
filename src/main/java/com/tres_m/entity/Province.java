package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import com.tres_m.dto.ProvinceDTO;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "provinces")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Serdeable
@Introspected
public class Province extends BaseEntity {

    @Column(nullable = false, length = 255)
    public String code;

    @Column(nullable = false, length = 255)
    public String description;

    public static Province fromDTO(ProvinceDTO dto) {
        Province province = new Province();
        province.setCode(dto.getCode());
        province.setDescription(dto.getDescription());
        return province;
    }

    @Override
    public String toString() {
        return "Province{" +
                "code='" + code + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
