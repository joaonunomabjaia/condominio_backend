package com.tres_m.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Data
@Introspected
@Serdeable
@Getter
@Setter
public class UserInvitedDTO {
    private String codeLink;

    private String firstName;
    private String lastName;
    private String phone;
    private String altPhone;       // novo campo
    private String email;

    private String password;
    private String confirmPassword;
    private boolean usePhoneAsUsername;
    private boolean isUserRegistered;
    private boolean resident;

    private String complexUuid;
    private String propertyUuid;
    private String userUuid; // se ja for registado
    private String roleType; // COMPLEX_ADMIN/LANDLORD/TENANT/WORKER

    private String sex;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date birthdate;
}
