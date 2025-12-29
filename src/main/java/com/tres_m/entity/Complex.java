package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import com.tres_m.enums.ComplexStatus;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(
        name = "complexes",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"complex_short_id"})
        }
)
@Getter
@Setter
@Serdeable
public class Complex extends BaseEntity {

    @Column(name = "complex_short_name", length = 10, nullable = false)
    private String complexShortName; // Ex.: CMD

    @Column(name = "complex_name", length = 255, nullable = false)
    private String complexName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "license_start_date")
    private Date licenseStartDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "license_end_date")
    private Date licenseEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private ComplexStatus status = ComplexStatus.INACTIVE;

    @Column(name = "license_key", length = 100)
    private String licenseKey;

    @Column(name = "administrative_minimum_quorum")
    private Integer administrativeMinimumQuorum;

    @Column(name = "number_of_properties")
    private Integer numberOfProperties;

    @Column(name = "access_device_months_after_payment")
    private Integer accessDeviceMonthsAfterPayment;

    @Column(name = "vehicles_limit")
    private Integer vehiclesLimit;

    @Column(name = "complex_logo", columnDefinition = "bytea")
    private byte[] complexLogo;

    @Column(name = "access_devices_limit")
    private Integer accessDevicesLimit;

    @Column(name = "complex_vat")
    private Double complexVat;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "district_uuid", nullable = false)
    private District district;

    @Column(name = "bairro_ou_localidade", length = 150)
    private String bairroOuLocalidade;

    @Column(name = "complex_address", length = 150)
    private String complexAddress;

    @Column(name = "latitude", length = 50)
    private String latitude;

    @Column(name = "longitude", length = 50)
    private String longitude;

    @Column(name = "nuit", length = 20)
    private String nuit;

    @Column(name = "complex_administrator_uuid", length = 50) // NOVO
    private String complexAdministratorUuid;

    @Column(name = "complex_administrator_name", length = 150) // NOVO
    private String complexAdministratorName;

    @Column(name = "quant_blocks")
    private Integer quantBlocks = 1; // valor inicial padrão

    @PrePersist
    public void prePersist() {
        if (quantBlocks == null) {
            quantBlocks = 1;
        }
    }

    @Override
    public String toString() {
        return "Complex{" +
                "uuid='" + getUuid() + '\'' +
                ", shortId='" + complexShortName + '\'' +
                ", name='" + complexName + '\'' +
                ", nuit='" + nuit + '\'' +
                ", numberOfProperties=" + numberOfProperties +
                ", district=" + (district != null ? district.getDescription() : "null") +
                ", quantBlocks=" + quantBlocks +
                '}';
    }
}
