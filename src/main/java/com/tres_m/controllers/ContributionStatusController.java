package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ContributionStatusDTO;
import com.tres_m.entity.ContributionStatus;
import com.tres_m.entity.User;
import com.tres_m.services.ContributionStatusService;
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
@Controller(RESTAPIMapping.CONTRIBUTION_STATUS)
@Tag(name = "ContributionStatus", description = "API para gestão de estados de contribuição")
public class ContributionStatusController {

    @Inject
    private ContributionStatusService service;

    @Inject
    private UserService userService;

    @Operation(summary = "Listar estados de contribuição (paginado)")
    @Get("/")
    public HttpResponse<?> getAll(@Nullable Pageable pageable) {

        if (pageable != null) {
            var page = service.findAll(pageable);
            return HttpResponse.ok(
                    PaginatedResponse.of(
                            page.getContent(),
                            page.getTotalSize(),
                            page.getPageable(),
                            "Estados encontrados"
                    )
            );
        }

        List<ContributionStatusDTO> list = service.findAll();
        return HttpResponse.ok(
                SuccessResponse.of("Estados encontrados", list)
        );
    }

    @Operation(summary = "Buscar estado por UUID")
    @Get("/{uuid}")
    public HttpResponse<?> getByUuid(@PathVariable String uuid) {
        ContributionStatusDTO dto = service.findByUuid(uuid)
                .orElseThrow(() ->
                        new HttpStatusException(
                                HttpStatus.NOT_FOUND,
                                "Estado de contribuição não encontrado"
                        )
                );

        return HttpResponse.ok(
                SuccessResponse.of("Estado encontrado", dto)
        );
    }

    @Operation(summary = "Criar estado de contribuição")
    @Post("/")
    public HttpResponse<?> create(
            @Body ContributionStatusDTO dto,
            Authentication authentication
    ) {

        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() ->
                        new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado")
                );

        ContributionStatus entity = dto.toEntity();
        ContributionStatusDTO saved = service.addOrEdit(entity, true, user);

        return HttpResponse.created(
                SuccessResponse.of("Estado criado com sucesso", saved)
        );
    }

    @Operation(summary = "Atualizar estado de contribuição")
    @Put("/{uuid}")
    public HttpResponse<?> update(
            @PathVariable String uuid,
            @Body ContributionStatusDTO dto,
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

        ContributionStatus entity = dto.toEntity();
        ContributionStatusDTO updated = service.addOrEdit(entity, false, user);

        return HttpResponse.ok(
                SuccessResponse.of("Estado atualizado com sucesso", updated)
        );
    }

    @Operation(summary = "Remover estado de contribuição")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        service.delete(uuid);
        return HttpResponse.ok(
                SuccessResponse.of("Estado removido com sucesso", null)
        );
    }
}
