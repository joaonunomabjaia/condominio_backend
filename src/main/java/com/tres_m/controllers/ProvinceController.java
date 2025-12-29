package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.base.BaseController;
import com.tres_m.dto.ProvinceDTO;
import com.tres_m.entity.Province;
import com.tres_m.services.ProvinceServince;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.inject.Inject;

import java.util.List;
import java.util.stream.Collectors;

@Secured(SecurityRule.IS_ANONYMOUS)
@Controller(RESTAPIMapping.PROVINCE)
public class ProvinceController extends BaseController {

    @Inject
    ProvinceServince provinceServie;

    @Operation(summary = "List or search provinces by description (paginated)")
    @Get
    public HttpResponse<?> listOrSearch(@Nullable @QueryValue("description") String description,
                                        @Nullable Pageable pageable) {

        Page<Province> provinces = !Utilities.stringHasValue(description)
                ? provinceServie.findAll(pageable)
                : provinceServie.searchByDescription(description, pageable);

        List<ProvinceDTO> provinceDTOS = provinces.getContent().stream()
                .map(ProvinceDTO::new)
                .collect(Collectors.toList());

        String message = provinces.getTotalSize() == 0
                ? "Sem Dados para esta pesquisa"
                : "Dados encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        provinceDTOS, // sempre passar lista (mesmo vazia)
                        provinces.getTotalSize(),
                        provinces.getPageable(),
                        message
                )
        );
    }
}
