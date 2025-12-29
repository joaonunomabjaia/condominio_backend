package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ChangeOwnerRequestDTO;
import com.tres_m.dto.ChangeTenatRequestDTO;
import com.tres_m.dto.PropertyDTO;
import com.tres_m.dto.PropertyRegisterDTO;
import com.tres_m.entity.*;
import com.tres_m.services.*;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.PROPERTY)
public class PropertyController {

    @Inject
    private PropertyService propertyService;

    @Inject
    private ComplexService complexService;

    @Inject
    private UserService userService;

    @Inject
    private ComplexBlockService complexBlockService;

    @Inject
    private TenantService tenantService;

    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);

    @Get
    public HttpResponse<?> listByComplex(@QueryValue("complexUuid") String complexUuid,
                                         @QueryValue(defaultValue = "0") int page,
                                         @QueryValue(defaultValue = "2000") int size
    ) {
        Complex complex = complexService.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));



        Pageable pageable = Pageable.from(page, size);

        Page<Property> properties = propertyService.findAllByComplex(complex, pageable);

//        properties.forEach(property -> {
//            property.getComplex().setDistrict(null);
//        });

        List<PropertyDTO> propertyDTOS = properties.getContent().stream()
                .map(PropertyDTO::new)
                .toList();

        String message = properties.getTotalSize() == 0
                ? "Sem dados para esta pesquisa"
                : "Dados encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        propertyDTOS,
                        properties.getTotalSize(),
                        properties.getPageable(),
                        message
                )
        );
    }

    @Get("/by-block")
    public HttpResponse<?> listByBlock (@QueryValue("blockUuid") String blockUuid, @Nullable Pageable pageable) {
        ComplexBlock complexBlock = complexBlockService.findByUuid(blockUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Bloco não encontrado"));

        Page<Property> properties = propertyService.findAllByComplexBlock(complexBlock, pageable);

        List<PropertyDTO> propertyDTOS = properties.getContent().stream()
                .map(PropertyDTO::new)
                .toList();

        String message = properties.getTotalSize() == 0
                ? "Sem dados para esta pesquisa"
                : "Dados encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        propertyDTOS,
                        properties.getTotalSize(),
                        properties.getPageable(),
                        message
                )
        );
    }

    @Post("/change-owner")
    public HttpResponse<?> changePropertyOwner(
            @Body ChangeOwnerRequestDTO changeOwnerRequestDTO,
            Authentication auth
    ) {
        try {
            LOG.info("📥 Recebido pedido para alterar proprietário: property={} newOwner={}",
                    changeOwnerRequestDTO.getPropertyUuid(), changeOwnerRequestDTO.getNewOwnerUuid());

            // 🔐 Utilizador autenticado
            String loggedUuid = (String) auth.getAttributes().get("userUuid");
            User loggedUser = userService.getByUuid(loggedUuid)
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador autenticado não encontrado"));

            // 🏠 Buscar Property
            Property property = propertyService.findByUuid(changeOwnerRequestDTO.getPropertyUuid())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));

            // 👤 Buscar novo proprietário
            User newOwner = userService.getByUuid(changeOwnerRequestDTO.getNewOwnerUuid())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Novo proprietário não encontrado"));

            // 🔄 Alterar
            propertyService.changePropertyOwner(property, newOwner, loggedUser);

            return HttpResponse.ok(
                    SuccessResponse.of("Proprietário da unidade alterado com sucesso", new PropertyDTO(property))
            );

        } catch (Exception e) {
            LOG.error("❌ Erro ao alterar proprietário: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Post("/change-tenant")
    public HttpResponse<?> changePropertyTenant(
            @Body ChangeTenatRequestDTO changeTenatRequestDTO,
            Authentication auth
    ) {
        try {
            LOG.info("📥 Recebido pedido para alterar tenant: property={} tenant={}",
                    changeTenatRequestDTO.getPropertyUuid(), changeTenatRequestDTO.getTenantUuid());

            // 🔐 Utilizador autenticado
            String loggedUuid = (String) auth.getAttributes().get("userUuid");
            User loggedUser = userService.getByUuid(loggedUuid)
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador autenticado não encontrado"));

            // 🏠 Buscar Property
            Property property = propertyService.findByUuid(changeTenatRequestDTO.getPropertyUuid())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));

            // 👤 Buscar Tenant
            Tenant tenant = tenantService.findByUuid(changeTenatRequestDTO.getTenantUuid())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Tenant não encontrado"));

            // 🔄 Alterar
            propertyService.changePropertyTenant(property, tenant, loggedUser);

            return HttpResponse.ok(
                    SuccessResponse.of("Tenant responsável alterado com sucesso", new PropertyDTO(property))
            );

        } catch (Exception e) {
            LOG.error("❌ Erro ao alterar tenant: {}", e.getMessage(), e);
            throw e;
        }
    }


    @Get("/{uuid}")
    public HttpResponse<?> findByUuid(@PathVariable String uuid) {
        Property property = propertyService.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));
        return HttpResponse.ok(SuccessResponse.of("Propriedade encontrada com sucesso", new PropertyDTO(property)));
    }

    @Post
    public HttpResponse<?> create(@Body PropertyRegisterDTO dto, Authentication auth) {
        String userUuid = (String) auth.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
        Complex complex = complexService.findByUuid(dto.getComplexUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));
        ComplexBlock complexBlock = complexBlockService.findByUuid(dto.getBlockUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Bloco não encontrado"));

        Property created = propertyService.create(dto, complex, complexBlock, user);
        return HttpResponse.created(SuccessResponse.of("Propriedade criada com sucesso", new PropertyDTO(created)));
    }

//    @Put
//    public HttpResponse<?> update(@Body PropertyDTO dto, Authentication auth) {
//        String userUuid = (String) auth.getAttributes().get("userUuid");
//        User user = userService.getByUuid(userUuid)
//                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
////        Complex complex = complexService.findByUuid(dto.getComplex().getUuid())
////                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));
//
//        Property updated = propertyService.update(dto, user);
//        return HttpResponse.ok(SuccessResponse.of("Propriedade atualizada com sucesso", new PropertyDTO(updated)));
//    }

    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        propertyService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.messageOnly("Propriedade eliminada com sucesso"));
    }
}
