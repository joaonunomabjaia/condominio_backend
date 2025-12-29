package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.base.BaseController;
import com.tres_m.dto.DistrictDTO;
import com.tres_m.entity.District;
import com.tres_m.services.DistrictService;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.inject.Inject;

import java.util.List;
import java.util.stream.Collectors;

@Secured(SecurityRule.IS_ANONYMOUS) // Permite qualquer usuário autenticado
@Controller(RESTAPIMapping.DISTRICT)
public class DistrictController extends BaseController {

    @Inject
    DistrictService districtService;

    @Operation(summary = "List or search districts by description (paginated)")
    @Get
    public HttpResponse<?> listOrSearch(@Nullable @QueryValue("description") String description,
                                        @Nullable Pageable pageable) {

        Page<District> districts = !Utilities.stringHasValue(description)
                ? districtService.findAll(pageable)
                : districtService.searchByDescription(description, pageable);

        List<DistrictDTO> districtDTOS = districts.getContent().stream()
                .map(DistrictDTO::new)
                .collect(Collectors.toList());

        String message = districts.getTotalSize() == 0
                ? "Sem Dados para esta pesquisa"
                : "Dados encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        districtDTOS, // sempre passar lista (mesmo vazia)
                        districts.getTotalSize(),
                        districts.getPageable(),
                        message
                )
        );
    }

    @Get("/province/{provinceUuid}")
    public HttpResponse<?> getDistrictsByProvince(@PathVariable String provinceUuid,
                                        @Nullable Pageable pageable) {

        Page<District> districts =  districtService.findByProvinceUuid(provinceUuid, pageable);

        List<DistrictDTO> districtDTOS = districts.getContent().stream()
                .map(DistrictDTO::new)
                .toList();

        String message = districts.getTotalSize() == 0
                ? "Sem Dados para esta provincia"
                : "Dados encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        districtDTOS, // sempre passar lista (mesmo vazia)
                        districts.getTotalSize(),
                        districts.getPageable(),
                        message
                )
        );
    }
}
