package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "recent_suppliers")
@Getter
@Setter
@NoArgsConstructor
public class RecentSupplier extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "user_supplier_id", nullable = false)
    private User supplier; // vendedor

    @ManyToOne
    @JoinColumn(name = "user_buyer_id", nullable = false)
    private User buyer; // Comprador

    @Temporal(TemporalType.TIMESTAMP)
    private Date suppliedAt; // quando foi fornecido
}

