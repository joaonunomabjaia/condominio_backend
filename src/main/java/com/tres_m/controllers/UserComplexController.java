package com.tres_m.controllers;

import com.tres_m.dto.UserComplexDTO;
import com.tres_m.services.UserComplexService;
import io.micronaut.http.annotation.*;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller("/user-complexes")
public class UserComplexController {

    private final UserComplexService userComplexService;

    public UserComplexController(UserComplexService userComplexService) {
        this.userComplexService = userComplexService;
    }

    // 🔹 GET paginado com filtros opcionais
    @Get("/")
    public Page<UserComplexDTO> getAll(
            @QueryValue(value = "page", defaultValue = "0") int page,
            @QueryValue(value = "size", defaultValue = "50") int size,
            @QueryValue(value = "userUuid", defaultValue = "") String userUuid,
            @QueryValue(value = "complexUuid", defaultValue = "") String complexUuid,
            @QueryValue(value = "userType", defaultValue = "") String userType
    ) {
        Pageable pageable = Pageable.from(page, size);
        return userComplexService.getAll(userUuid, complexUuid, userType, pageable);
    }

    // 🔹 GET por UUID do UserComplex
    @Get("/{uuid}")
    public UserComplexDTO getById(String uuid) {
        return userComplexService.getById(uuid);
    }

//    // 🔹 POST salvar
//    @Post("/")
//    public UserComplexDTO save(@Body UserComplexDTO dto) {
//        return userComplexService.save(dto);
//    }
//
//    // 🔹 PUT atualizar
//    @Put("/")
//    public UserComplexDTO update(@Body UserComplexDTO dto) {
//        return userComplexService.update(dto);
//    }

    // 🔹 DELETE por UUID
    @Delete("/{uuid}")
    public void delete(String uuid) {
        userComplexService.delete(uuid);
    }
}
