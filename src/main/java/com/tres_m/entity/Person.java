package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "person")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@Serdeable
public class Person extends BaseEntity {

    @Column(name = "first_name", length = 100, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 100, nullable = false)
    private String lastName;

    @Column(length = 10)
    private String sex;

    @Temporal(TemporalType.TIMESTAMP)
    private Date birthdate;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "alternative_phone", length = 20)
    private String alternativePhone;

    @Column(name = "profile_image", columnDefinition = "bytea")
    private byte[] profileImage;

    // Dados de endereco serao herdados do condominio, se o user informar que e' morador interno, caso contrario ele devera preencher
    @ManyToOne
    @JoinColumn(name = "district_uuid", nullable = false)
    private District district;

    @Column(name = "bairro_ou_localidade", length = 150)
    private String bairroOuLocalidade;

    @Column(name = "latitude", length = 50)
    private String latitude;

    @Column(name = "longitude", length = 50)
    private String longitude;
}