package com.tres_m.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Complex;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class ComplexDTO extends BaseEntityDTO {

    private String complexShortName;
    private String complexName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
    private Date licenseStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
    private Date licenseEndDate;

    private String licenseKey;
    private Integer administrativeMinimumQuorum;
    private Integer numberOfProperties;
    private Integer quantBlocks;
    private Integer accessDeviceMonthsAfterPayment;
    private Integer vehiclesLimit;
    private Integer accessDevicesLimit;
    private Double complexVat;

    private DistrictDTO district;
    private String bairroOuLocalidade;
    private String complexAddress;
    private String latitude;
    private String longitude;


    private String complexAdministratorUuid;
    private String complexAdministratorName;

    @Creator
    public ComplexDTO() {
    }

    public ComplexDTO(Complex complex) {
        super(complex);
        this.complexShortName = complex.getComplexShortName();
        this.complexName = complex.getComplexName();
        this.licenseStartDate = complex.getLicenseStartDate();
        this.licenseEndDate = complex.getLicenseEndDate();
        this.licenseKey = complex.getLicenseKey();
        this.administrativeMinimumQuorum = complex.getAdministrativeMinimumQuorum();
        this.numberOfProperties = complex.getNumberOfProperties();
        this.accessDeviceMonthsAfterPayment = complex.getAccessDeviceMonthsAfterPayment();
        this.vehiclesLimit = complex.getVehiclesLimit();
        this.accessDevicesLimit = complex.getAccessDevicesLimit();
        this.complexVat = complex.getComplexVat();
        this.bairroOuLocalidade = complex.getBairroOuLocalidade();
        this.complexAddress = complex.getComplexAddress();
        this.latitude = complex.getLatitude();
        this.longitude = complex.getLongitude();
        this.quantBlocks = complex.getQuantBlocks();

        this.complexAdministratorUuid = complex.getComplexAdministratorUuid();
        this.complexAdministratorName = complex.getComplexAdministratorName();

        if (complex.getDistrict() != null) {
            this.district = new DistrictDTO(complex.getDistrict());
        }
    }

    public Complex toEntity() {
        Complex entity = new Complex();
        entity.setUuid(getUuid());
        entity.setComplexShortName(this.complexShortName);
        entity.setComplexName(this.complexName);
        entity.setLicenseStartDate(this.licenseStartDate);
        entity.setLicenseEndDate(this.licenseEndDate);
        entity.setLicenseKey(this.licenseKey);
        entity.setAdministrativeMinimumQuorum(this.administrativeMinimumQuorum);
        entity.setNumberOfProperties(this.numberOfProperties);
        entity.setAccessDeviceMonthsAfterPayment(this.accessDeviceMonthsAfterPayment);
        entity.setVehiclesLimit(this.vehiclesLimit);
        entity.setAccessDevicesLimit(this.accessDevicesLimit);
        entity.setComplexVat(this.complexVat);
        entity.setBairroOuLocalidade(this.bairroOuLocalidade);
        entity.setComplexAddress(this.complexAddress);
        entity.setLatitude(this.latitude);
        entity.setLongitude(this.longitude);

        if (this.district != null) {
//            entity.setDistrict(this.district.toEntity());
        }

        return entity;
    }
}
