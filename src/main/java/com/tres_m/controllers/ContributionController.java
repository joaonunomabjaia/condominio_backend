package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ContributionDTO;
import com.tres_m.entity.Contribution;
import com.tres_m.services.ContributionService;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.CONTRIBUTION)
@Tag(name = "Contribution")
public class ContributionController {

    @Inject
    private ContributionService service;

    @Get("/complex/{complexUuid}")
    public HttpResponse<?> listByComplex(
            @PathVariable String complexUuid,
            @Nullable Pageable pageable
    ) {
        var page = service.findByComplex(complexUuid, pageable);
        return HttpResponse.ok(
                PaginatedResponse.of(
                        page.getContent().stream().map(ContributionDTO::new).toList(),
                        page.getTotalSize(),
                        page.getPageable(),
                        "Contribuições encontradas"
                )
        );
    }

    @Post
    public HttpResponse<?> create(
            @QueryValue String complexUuid,
            @QueryValue String propertyUuid,
            @QueryValue String statusUuid,
            @Nullable @QueryValue String payToAccountUuid,
            @Body Contribution entity
    ) {
        Contribution saved = service.create(
                complexUuid,
                propertyUuid,
                statusUuid,
                payToAccountUuid,
                entity
        );

        return HttpResponse.created(
                SuccessResponse.of("Contribuição criada com sucesso", new ContributionDTO(saved))
        );
    }
}
