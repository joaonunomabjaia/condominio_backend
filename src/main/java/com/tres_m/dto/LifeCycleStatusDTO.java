package com.tres_m.dto;

import com.tres_m.util.LifeCycleStatus;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
public class LifeCycleStatusDTO {

    @NotNull
    private LifeCycleStatus lifeCycleStatus;
}
