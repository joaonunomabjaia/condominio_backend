package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.AccountTypeDTO;
import com.tres_m.entity.AccountType;
import com.tres_m.entity.User;
import com.tres_m.services.AccountTypeService;
import com.tres_m.services.UserService;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;

import java.util.List;


@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.ACCOUNT_TYPE)
@Tag(name = "AccountType", description = "API para gestão de tipos de conta")
public class AccountTypeController {

    @Inject
    private AccountTypeService accountTypeService;

    @Inject
    private UserService userService;

    @Operation(summary = "Listar tipos de conta")
    @Get("/")
    public HttpResponse<?> getAll(@Nullable Pageable pageable) {
        if (pageable != null) {
            var page = accountTypeService.findAll(pageable);
            return HttpResponse.ok(
                    PaginatedResponse.of(
                            page.getContent(),
                            page.getTotalSize(),
                            page.getPageable(),
                            "Tipos de conta encontrados"
                    )
            );
        }
        List<AccountTypeDTO> list = accountTypeService.findAll();
        return HttpResponse.ok(SuccessResponse.of("Tipos de conta encontrados", list));
    }

    @Operation(summary = "Buscar tipo de conta por UUID")
    @Get("/{uuid}")
    public HttpResponse<?> getByUuid(@PathVariable String uuid) {
        AccountTypeDTO dto = accountTypeService.findByUuid(uuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Tipo de conta não encontrado")
                );
        return HttpResponse.ok(SuccessResponse.of("Tipo de conta encontrado", dto));
    }

    @Operation(summary = "Criar tipo de conta")
    @Post("/")
    public HttpResponse<?> create(@Body AccountTypeDTO dto, Authentication authentication) {
        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        AccountType entity = dto.toEntity();
        AccountTypeDTO saved = accountTypeService.addOrEdit(entity, true, user);

        return HttpResponse.created(SuccessResponse.of("Tipo de conta criado com sucesso", saved));
    }

    @Operation(summary = "Atualizar tipo de conta")
    @Put("/{uuid}")
    public HttpResponse<?> update(@PathVariable String uuid, @Body AccountTypeDTO dto, Authentication authentication) {
        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        if (!uuid.equals(dto.getUuid())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID do path não coincide com o body");
        }

        AccountType entity = dto.toEntity();
        AccountTypeDTO updated = accountTypeService.addOrEdit(entity, false, user);

        return HttpResponse.ok(SuccessResponse.of("Tipo de conta atualizado com sucesso", updated));
    }

    @Operation(summary = "Remover tipo de conta")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        accountTypeService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.of("Tipo de conta removido com sucesso", null));
    }
}
