package com.tres_m.error;

import com.tres_m.api.RestAPIResponse;
import io.micronaut.serde.annotation.Serdeable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Serdeable
public class PddAPIError implements RestAPIResponse {

    private int status;
    private String error;
    private String message;

    public PddAPIError(int code, String message) {
    }
}
