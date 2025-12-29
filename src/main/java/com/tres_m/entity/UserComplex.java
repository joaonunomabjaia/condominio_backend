package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_complexes")
@Getter
@Setter
@Serdeable
public class UserComplex extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "user_uuid", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "complex_uuid", nullable = false)
    private Complex complex;


    // 🔹 Tipo do usuário nesta complex
    @Column(name = "user_type", length = 50)
    private String userType;

    // Este campo pode ser null, ele ira nos informar a que unidade este user pertence nesse condominio
    @ManyToOne
    @JoinColumn(name = "property_uuid", nullable = false)
    private Property property;

    @Column(name = "is_complex_administrator", nullable = false) // NOVO
    private boolean isComplexAdministrator = false;

    @Column(name = "is_property_administrator", nullable = false) // NOVO
    private boolean isPropertyAdministrator = false;

    public UserComplex() {}

    public UserComplex(User user, Complex complex, String userType) {
        this.user = user;
        this.complex = complex;
        this.userType = userType;
    }

    @Override
    public String toString() {
        return "UserComplex{" +
                "user=" + user +
                ", complex=" + complex +
                ", userType='" + userType + '\'' +
                '}';
    }
}
