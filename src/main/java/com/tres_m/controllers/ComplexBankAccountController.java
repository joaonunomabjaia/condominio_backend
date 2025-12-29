package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ComplexBankAccountDTO;
import com.tres_m.entity.ComplexBankAccount;
import com.tres_m.services.ComplexBankAccountService;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.COMPLEX_BANK_ACCOUNT)
@Tag(name = "ComplexBankAccount", description = "API para contas bancárias do condomínio")
public class ComplexBankAccountController {

    @Inject
    private ComplexBankAccountService service;

    @Operation(summary = "Listar contas bancárias do condomínio")
    @Get("/complex/{complexUuid}")
    public HttpResponse<?> listByComplex(
            @PathVariable String complexUuid,
            @Nullable Pageable pageable
    ) {
        if (pageable != null) {
            var page = service.findByComplex(complexUuid, pageable);
            return HttpResponse.ok(
                    PaginatedResponse.of(
                            page.getContent(),
                            page.getTotalSize(),
                            page.getPageable(),
                            "Contas encontradas"
                    )
            );
        }

        return HttpResponse.ok(
                SuccessResponse.of(
                        "Contas encontradas",
                        service.findByComplex(complexUuid)
                )
        );
    }

    @Operation(summary = "Buscar conta bancária por UUID")
    @Get("/{uuid}")
    public HttpResponse<?> getByUuid(@PathVariable String uuid) {
        return HttpResponse.ok(
                SuccessResponse.of(
                        "Conta encontrada",
                        service.findByUuid(uuid)
                )
        );
    }

    @Operation(summary = "Criar conta bancária do condomínio")
    @Post("/")
    public HttpResponse<?> create(
            @QueryValue String complexUuid,
            @QueryValue String bankUuid,
            @QueryValue String bankBranchUuid,
            @QueryValue String accountTypeUuid,
            @Body ComplexBankAccountDTO entityDTO
    ) {
        return HttpResponse.created(
                SuccessResponse.of(
                        "Conta criada com sucesso",
                        service.create(
                                complexUuid,
                                bankUuid,
                                bankBranchUuid,
                                accountTypeUuid,
                                entityDTO.toEntity()
                        )
                )
        );
    }

    @Operation(summary = "Atualizar conta bancária")
    @Put("/{uuid}")
    public HttpResponse<?> update(
            @PathVariable String uuid,
            @Body ComplexBankAccountDTO entityDTO
    ) {
        return HttpResponse.ok(
                SuccessResponse.of(
                        "Conta atualizada com sucesso",
                        service.update(uuid, entityDTO.toEntity())
                )
        );
    }

    @Operation(summary = "Remover conta bancária")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        service.delete(uuid);
        return HttpResponse.ok(
                SuccessResponse.of("Conta removida com sucesso", null)
        );
    }
}
