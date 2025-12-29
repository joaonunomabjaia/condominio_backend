package com.tres_m.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Serdeable
public class RegisterComplexRequestDTO {

    // Dados do admin (Person)
    private String firstName;
    private String lastName;
    private String phone;
    private String altPhone;
    private String email;
    private String password;
    private String confirmPassword;
    private boolean usePhoneAsUsername;

    // Agora recebemos apenas o value ("M" ou "F")
    private String sex;

//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date birthdate;

    // Dados do condomínio
    private String complexName;
    private String complexShortName;
    private String complexAddress;
    private String bairroOuLocalidade;
    private String nuit;

    private String provinceUuid;
    private String districtUuid;

    private String complexType; // HORIZONTAL | VERTICAL | MISTO

    private List<BlockDTO> blocks;

    @Getter
    @Setter
    @Serdeable
    public static class BlockDTO {
        private String blockType;   // receberemos somente o value → "HORIZONTAL" | "VERTICAL"
        private String blockName;
        private Integer quantUnits;
    }
}
