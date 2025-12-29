package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import com.tres_m.dto.DistrictDTO;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "districts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Serdeable
@Introspected
public class District extends BaseEntity {

    @Column(nullable = false, length = 255)
    public String code;

    @Column(nullable = false, length = 255)
    public String description;

    @ManyToOne
    @JoinColumn(name = "province_uuid", nullable = false)
    public Province province;

    // Método estático para converter DistrictDTO em District
    public static District fromDTO(DistrictDTO dto) {
        District district = new District();
        district.setCode(dto.getCode());
        district.setDescription(dto.getDescription());

        if (dto.getProvince() != null) {
            district.setProvince(Province.fromDTO(dto.getProvince()));
        }

        return district;
    }

    @Override
    public String toString() {
        return "District{" +
                "code='" + code + '\'' +
                ", description='" + description + '\'' +
                ", province=" + province +
                '}';
    }
}
