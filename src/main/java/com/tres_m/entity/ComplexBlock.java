package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import com.tres_m.enums.BlockType;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "complex_blocks",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"complex_uuid", "block_name"})
        }
)
@Getter
@Setter
@Serdeable
public class ComplexBlock extends BaseEntity {

    @Column(name = "block_name", length = 100, nullable = false)
    private String blockName; // Ex.: A, B, C, Bloco Norte, Torre 1...

    @Column(name = "quant_units", nullable = false)
    private Integer quantUnits = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "block_type", length = 20, nullable = false)
    private BlockType blockType;

    @Column(name = "block_status", length = 20, nullable = false)
    private String blockStatus = "ACTIVE";

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "complex_uuid", nullable = false)
    private Complex complex;

    @Override
    public String toString() {
        return "ComplexBlock{" +
                "uuid='" + getUuid() + '\'' +
                ", blockName='" + blockName + '\'' +
                ", quantUnits=" + quantUnits +
                ", blockType=" + blockType +
                ", blockStatus=" + blockStatus +
                ", complex=" + (complex != null ? complex.getComplexName() : "null") +
                '}';
    }
}
