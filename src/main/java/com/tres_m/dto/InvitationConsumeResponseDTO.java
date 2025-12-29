package com.tres_m.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Serdeable
@Getter
@Setter
public class InvitationConsumeResponseDTO {
    private String status;       // SUCCESS | USER_NOT_FOUND
    private String message;      // mensagem amigável
    private String registerUrl;  // quando user não existe
    private String userUuid;     // quando user já existe
}
