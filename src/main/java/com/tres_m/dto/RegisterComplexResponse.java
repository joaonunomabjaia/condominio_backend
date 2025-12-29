package com.tres_m.dto;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public class RegisterComplexResponse {
    private String status;
    private UserDTO user;
    private ComplexDTO complex;

    public RegisterComplexResponse(String status, UserDTO user, ComplexDTO complex) {
        this.status = status;
        this.user = user;
        this.complex = complex;
    }
}

