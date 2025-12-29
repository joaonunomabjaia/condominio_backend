package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ComplexCodeDTO;
import com.tres_m.dto.InvitationConsumeResponseDTO;
import com.tres_m.dto.InvitationRequestDTO;
import com.tres_m.dto.UserInvitedDTO;
import com.tres_m.entity.ComplexCode;
import com.tres_m.entity.User;
import com.tres_m.services.ComplexCodeService;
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
import java.util.Optional;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.COMPLEX_CODE)
@Tag(name = "ComplexCode", description = "API for managing complex codes")
public class ComplexCodeController {

    @Inject
    private ComplexCodeService complexCodeService;

    @Inject
    private UserService userService;

    @Operation(summary = "Get all codes for a complex")
    @Get("/{complexUuid}/complex")
    public HttpResponse<?> getCodesByComplex(@PathVariable String complexUuid) {
        List<ComplexCode> codes = complexCodeService.findByComplex(complexUuid);
        List<ComplexCodeDTO> dtos = codes.stream().map(ComplexCodeDTO::new).toList();
        String message = dtos.isEmpty() ? "Sem códigos para este complexo" : "Códigos encontrados";
        return HttpResponse.ok(SuccessResponse.of(message, dtos));
    }

    @Operation(summary = "Generate a new complex code")
    @Post("/generate")
    public HttpResponse<?> generateCode(@Body ComplexCodeDTO dto, Authentication authentication) {

        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        String complexUuid = dto.getComplex().getUuid();
        String propertyUuid = dto.getProperty() != null ? dto.getProperty().getUuid() : null;

        ComplexCode newCode = complexCodeService.generateCode(
                complexUuid,
                propertyUuid,
                dto.getInvitationRole(),
                user,
                dto.getExpiryDate()
        );

        return HttpResponse.created(SuccessResponse.of("Código gerado com sucesso", new ComplexCodeDTO(newCode)));
    }

    @Operation(summary = "Get all codes created by a user UUID (paginated)")
    @Get("/{userUuid}/user")
    public HttpResponse<?> getCodesByUser(@PathVariable String userUuid, @Nullable Pageable pageable) {

        var page = complexCodeService.findByCreatedBy(userUuid, pageable);

        List<ComplexCodeDTO> dtos = page.getContent().stream()
                .map(ComplexCodeDTO::new)
                .toList();

        String message = page.getTotalSize() == 0
                ? "Sem códigos associados a este utilizador"
                : "Códigos encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        dtos,
                        page.getTotalSize(),
                        page.getPageable(),
                        message
                )
        );
    }


    @Operation(summary = "Mark a code as used")
    @Put("/use/{code}")
    public HttpResponse<?> markAsUsed(@PathVariable String code, Authentication authentication) {
        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        ComplexCode updated = complexCodeService.markAsUsed(code, user);
        return HttpResponse.ok(SuccessResponse.of("Código marcado como usado com sucesso", new ComplexCodeDTO(updated)));
    }


    @Secured(SecurityRule.IS_ANONYMOUS)
    // GET pelo codeLink (para o convite)
    @Get("/code-link/{codeLink}")
    public HttpResponse<?> getByCodeLink(@PathVariable String codeLink) {
        ComplexCode code = complexCodeService.findByCode(codeLink)
                .orElseThrow(() -> new RuntimeException("Código não encontrado"));
        ComplexCodeDTO dto = new ComplexCodeDTO(code);

        // verificar se o user ja esta na BD
        Optional<User> possibleUser = userService.findByEmail(code.getEmailDestination());
        if(possibleUser.isPresent()) {
            dto.setIsUserRegistered(true);
            dto.setPossibleUserUuid(possibleUser.get().getUuid());
            dto.setCodeLink(code.getCodeLink());
        }
        return HttpResponse.ok(dto);
    }

    @Secured(SecurityRule.IS_ANONYMOUS)
    // POST para consumir o convite
    @Post("/consume")
    public HttpResponse<?> consumeInvitation(
            @Body UserInvitedDTO userInvited) {

        InvitationConsumeResponseDTO response = complexCodeService.consumeInvitation(userInvited);
        return HttpResponse.ok(response);
    }

    @Operation(summary = "Get code details by UUID")
    @Get("/{uuid}")
    public HttpResponse<?> findByUuid(@PathVariable String uuid) {
        ComplexCode code = complexCodeService.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Código não encontrado"));

        return HttpResponse.ok(SuccessResponse.of("Código encontrado", new ComplexCodeDTO(code)));
    }

    @Operation(summary = "Initation request")
    @Post("/invitation")
    public HttpResponse<?> invitation(@Body InvitationRequestDTO invitationRequestDTO, Authentication authentication) {
        String userUuid = (String) authentication.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        ComplexCode created = complexCodeService.invitation(invitationRequestDTO, user);
        return HttpResponse.ok(SuccessResponse.of("Convite enviado com sucesso", new ComplexCodeDTO(created)));
    }

}
