package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.BankBranchDTO;
import com.tres_m.entity.Bank;
import com.tres_m.entity.BankBranch;
import com.tres_m.entity.User;
import com.tres_m.services.BankBranchService;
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
@Controller(RESTAPIMapping.BANK_BRANCH)
@Tag(name = "BankBranch", description = "API for managing bank branches")
public class BankBranchController {

    @Inject
    private BankBranchService bankBranchService;

    @Inject
    private UserService userService;
    @Inject
    private BankService bankService;


    @Operation(summary = "Get all bank branches (paginated)")
    @Get("/")
    public HttpResponse<?> getAll(@Nullable Pageable pageable) {
        if (pageable != null) {
            var page = bankBranchService.findAll(pageable);
            return HttpResponse.ok(
                    PaginatedResponse.of(
                            page.getContent(),
                            page.getTotalSize(),
                            page.getPageable(),
                            "Agências encontradas"
                    )
            );
        } else {
            List<BankBranchDTO> dtos = bankBranchService.findAll();
            return HttpResponse.ok(
                    SuccessResponse.of("Agências encontradas", dtos)
            );
        }
    }

    @Operation(summary = "Get bank branches by bank UUID")
    @Get("/bank/{bankUuid}")
    public HttpResponse<?> getByBankUuid(@PathVariable String bankUuid) {

        Bank bank = bankService.findByUuid1(bankUuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Banco não encontrado")
                );

        List<BankBranchDTO> branches = bankBranchService.findByBank(bank);

        return HttpResponse.ok(
                SuccessResponse.of("Agências encontradas", branches)
        );
    }


    @Operation(summary = "Create bank branch")
    @Post("/")
    public HttpResponse<?> create(
            @Body BankBranchDTO dto,
            Authentication authentication
    ) {

        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado")
                );

        BankBranch branch = dto.toEntity();
        BankBranchDTO saved = bankBranchService.addOrEdit(branch, true, user);

        return HttpResponse.created(
                SuccessResponse.of("Agência criada com sucesso", saved)
        );
    }

    @Operation(summary = "Update bank branch")
    @Put("/{uuid}")
    public HttpResponse<?> update(
            @PathVariable String uuid,
            @Body BankBranchDTO dto,
            Authentication authentication
    ) {

        if (!uuid.equals(dto.getUuid())) {
            throw new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "UUID do path não coincide com o body"
            );
        }

        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado")
                );

        BankBranch branch = dto.toEntity();
        BankBranchDTO updated = bankBranchService.addOrEdit(branch, false, user);

        return HttpResponse.ok(
                SuccessResponse.of("Agência atualizada com sucesso", updated)
        );
    }

    @Operation(summary = "Delete bank branch")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        bankBranchService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.of("Agência removida com sucesso", null));
    }
}
