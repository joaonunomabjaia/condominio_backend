package com.tres_m.error;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public class ErrorResponse {
    private String message;

    public ErrorResponse(String message) {
        this.message = message;
    }

    // Getter e Setter
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
