package com.tres_m.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.Person;
import com.tres_m.base.BaseEntity;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class PersonDTO extends BaseEntityDTO {

    private String firstName;
    private String lastName;

    private String sex;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date birthdate;

    private String bairroOuLocalidade;
    private String latitude;
    private String longitude;

    private String phone;
    private String alternativePhone;

    private DistrictDTO district;

    public PersonDTO() {}

    public PersonDTO(Person person) {
        super(person);
        this.firstName = person.getFirstName();
        this.lastName = person.getLastName();
        this.sex = person.getSex();
        this.birthdate = person.getBirthdate();
        this.bairroOuLocalidade = person.getBairroOuLocalidade();
        this.latitude = person.getLatitude();
        this.longitude = person.getLongitude();
        this.phone = person.getPhone();
        this.alternativePhone = person.getAlternativePhone();
        this.district = new DistrictDTO(person.getDistrict());
    }

    @Override
    public BaseEntity toEntity() {
        return null;
    }
}
