package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.BankDTO;
import com.tres_m.entity.Bank;
import com.tres_m.entity.User;
import com.tres_m.services.BankService;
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
import jakarta.inject.Inject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.BANK)
@Tag(name = "Bank", description = "API for managing banks")
public class BankController {

    @Inject
    private BankService bankService;

    @Inject
    UserService userService;

    @Operation(summary = "Get all banks (paginated)")
    @Get("/")
    public HttpResponse<?> getAll(@Nullable Pageable pageable) {
        if (pageable != null) {
            var page = bankService.findAll(pageable);
            return HttpResponse.ok(PaginatedResponse.of(page.getContent(), page.getTotalSize(), page.getPageable(), "Bancos encontrados"));
        } else {
            List<BankDTO> dtos = bankService.findAll();
            return HttpResponse.ok(SuccessResponse.of("Bancos encontrados", dtos));
        }
    }

    @Operation(summary = "Get bank by UUID")
    @Get("/{uuid}")
    public HttpResponse<?> getByUuid(@PathVariable String uuid) {
        BankDTO dto = bankService.findByUuid(uuid)
                .orElseThrow(() -> new io.micronaut.http.exceptions.HttpStatusException(HttpStatus.NOT_FOUND, "Banco não encontrado"));
        return HttpResponse.ok(SuccessResponse.of("Banco encontrado", dto));
    }

    @Operation(summary = "Create bank")
    @Post("/")
    public HttpResponse<?> create(@Body BankDTO dto, Authentication authentication) {

        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Bank bank = dto.toEntity();
        BankDTO saved = bankService.addOrEdit(bank, true, user);

        return HttpResponse.created(
                SuccessResponse.of("Banco criado com sucesso", saved)
        );
    }

    @Operation(summary = "Update bank")
    @Put("/{uuid}")
    public HttpResponse<?> update(
            @PathVariable String uuid,
            @Body BankDTO dto,
            Authentication authentication
    ) {

        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        if (!uuid.equals(dto.getUuid())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID do path não coincide com o body");
        }

        Bank bank = dto.toEntity();
        BankDTO updated = bankService.addOrEdit(bank, false, user);

        return HttpResponse.ok(
                SuccessResponse.of("Banco atualizado com sucesso", updated)
        );
    }


    @Operation(summary = "Delete bank")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        bankService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.of("Banco removido com sucesso", null));
    }
}
