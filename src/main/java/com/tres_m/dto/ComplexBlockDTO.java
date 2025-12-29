package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.ComplexBlock;
import com.tres_m.enums.BlockType;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class ComplexBlockDTO extends BaseEntityDTO {

    private String blockName;
    private Integer quantUnits;
    private String blockType;       // armazenado como string ("HORIZONTAL", "VERTICAL")
    private String blockStatus;     // ACTIVE / INACTIVE
    private ComplexDTO complex;     // opcional, só quando precisar exibir

    @Creator
    public ComplexBlockDTO() {
    }

    public ComplexBlockDTO(ComplexBlock entity) {
        super(entity);
        this.blockName = entity.getBlockName();
        this.quantUnits = entity.getQuantUnits();
        this.blockType = entity.getBlockType() != null ? entity.getBlockType().name() : null;
        this.blockStatus = entity.getBlockStatus();

        if (entity.getComplex() != null) {
            this.complex = new ComplexDTO(entity.getComplex());
        }
    }

    public ComplexBlock toEntity() {
        ComplexBlock entity = new ComplexBlock();
        entity.setUuid(this.getUuid());
        entity.setBlockName(this.blockName);
        entity.setQuantUnits(this.quantUnits);

        if (this.blockType != null) {
            entity.setBlockType(BlockType.valueOf(this.blockType));
        }

        entity.setBlockStatus(this.blockStatus);

        // Não setamos Complex aqui — igual ao teu padrão
        return entity;
    }
}
