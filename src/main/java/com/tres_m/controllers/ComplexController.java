package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ComplexDTO;
import com.tres_m.dto.RegisterComplexRequestDTO;
import com.tres_m.dto.UploadedFileDTO;
import com.tres_m.dto.ValidateOtpDTO;
import com.tres_m.entity.Complex;
import com.tres_m.entity.District;
import com.tres_m.entity.UploadedFile;
import com.tres_m.entity.User;
import com.tres_m.services.ComplexService;
import com.tres_m.services.DistrictService;
import com.tres_m.services.FileUploadService;
import com.tres_m.services.UserService;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.*;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.http.multipart.CompletedFileUpload;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.COMPLEX)
@Tag(name = "Complex", description = "API for managing condominium complexes")
public class ComplexController {

    @Inject
    private ComplexService complexService;

    @Inject
    private UserService userService;

    @Inject
    private DistrictService districtService;

    @Inject
    FileUploadService fileUploadService;

    @Secured(SecurityRule.IS_ANONYMOUS)
    // Exemplo de teste de upload
    @Post(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA, produces = MediaType.APPLICATION_JSON
    )
    public HttpResponse<?> upload(
            @Part("file") CompletedFileUpload file,
            @Part("entityType") String entityType,
            @Part("entityUuid") String entityUuid,
            @Part("fileType") String fileType
    ) {
//        String userUuid = (String) authentication.getAttributes().get("userUuid");
//        User user = userService.getByUuid(userUuid)
//                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
        try {
            UploadedFile uploaded = fileUploadService.upload(
                    file, entityType, entityUuid, fileType
            );
            return HttpResponse.ok(new UploadedFileDTO(uploaded));
        } catch (Exception e) {
            throw new HttpStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erro ao fazer upload do ficheiro"
            );

        }
    }


    @Operation(summary = "List or search complexes by username (paginated)")
    @Get
    public HttpResponse<?> listOrSearch(@Nullable @QueryValue("username") String username,
                                        @Nullable Pageable pageable,
                                        Authentication authentication) {

        Page<Complex> complexes = Utilities.stringHasValue(username)
                ? complexService.searchByUsername(username, pageable)
                : complexService.findAll(pageable);

        List<ComplexDTO> complexDTOs = complexes.getContent().stream()
                .map(ComplexDTO::new)
                .toList();

        String message = complexes.getTotalSize() == 0
                ? "Sem dados para esta pesquisa"
                : "Dados encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        complexDTOs,
                        complexes.getTotalSize(),
                        complexes.getPageable(),
                        message
                )
        );
    }

    @Post("/by-uuids")
    public HttpResponse<?> getByUuids(
            @Body List<String> complexUuids,
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "1000") int size
    ) {
        if (complexUuids == null) complexUuids = List.of(); // segurança

        Pageable pageable = Pageable.from(page, size);

        Page<Complex> complexes = complexService.findByUuids(complexUuids, pageable);

        List<ComplexDTO> dtos = complexes.getContent().stream()
                .map(ComplexDTO::new)
                .toList();

        return HttpResponse.ok(
                PaginatedResponse.of(dtos, complexes.getTotalSize(), complexes.getPageable(), "OK")
        );
    }


    @Secured(SecurityRule.IS_ANONYMOUS)
    @Operation(summary = "Validate OTP sent to the admin's email")
    @Post("/validate-otp")
    public HttpResponse<?> validateOtp(@Body ValidateOtpDTO dto) {
        try {
            var user = complexService.validateOtp(dto.getEmail(), dto.getOtp());
            return HttpResponse.ok(
                    SuccessResponse.of(
                            "Conta verificada com sucesso. Pode fazer login.",
                            user.getEmail()
                    )
            );
        } catch (HttpStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao validar OTP");
        }
    }




    @Operation(summary = "Get complex by UUID")
    @Get("/{uuid}")
    public HttpResponse<?> findByUuid(@PathVariable String uuid) {
        Optional<Complex> optional = complexService.findByUuid(uuid);
        return optional.map(complex ->
                HttpResponse.ok(SuccessResponse.of("Complexo encontrado com sucesso", new ComplexDTO(complex)))
        ).orElse(HttpResponse.notFound());
    }

    @Operation(summary = "Create a new complex")
    @Post
    public HttpResponse<?> create(@Body ComplexDTO dto, Authentication authentication) {
        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
        District district = districtService.findByUuid(dto.getDistrict().getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Distrito não encontrado"));
        Complex complex = dto.toEntity();
        complex.setDistrict(district);
        Complex created = complexService.create(complex, user);
        return HttpResponse.created(SuccessResponse.of("Complexo criado com sucesso", new ComplexDTO(created)));
    }

    @Secured(SecurityRule.IS_ANONYMOUS)
    @Operation(summary = "Create a new complex with its admin")
    @Post("/register")
    public HttpResponse<?> register(@Body RegisterComplexRequestDTO dto) {
        try {
            Complex created = complexService.registerComplex(dto);
            return HttpResponse.created(
                    SuccessResponse.of("Complexo criado com sucesso", new ComplexDTO(created))
            );
        } catch (Exception e) {
            throw new HttpStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }


    @Operation(summary = "Update an existing complex")
    @Put
    public HttpResponse<?> update(@Body ComplexDTO dto, Authentication authentication) {
        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
        District district = districtService.findByUuid(dto.getDistrict().getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Distrito não encontrado"));
        Complex complex = dto.toEntity();
        complex.setDistrict(district);
        Complex updated = complexService.update(complex, user);
        return HttpResponse.ok(SuccessResponse.of("Complexo atualizado com sucesso", new ComplexDTO(updated)));
    }

    @Operation(summary = "Delete a complex by UUID")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        complexService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.messageOnly("Complexo eliminado com sucesso"));
    }

//    @Operation(summary = "Activate or deactivate a complex")
//    @Put("/{uuid}/status")
//    public HttpResponse<?> updateLifeCycleStatus(@PathVariable String uuid, @Body LifeCycleStatusDTO dto) {
//        Complex updatedComplex = complexService.updateLifeCycleStatus(uuid, dto.getLifeCycleStatus());
//        return HttpResponse.ok(SuccessResponse.of("Estado do complexo atualizado com sucesso", new ComplexDTO(updatedComplex)));
//    }
}
