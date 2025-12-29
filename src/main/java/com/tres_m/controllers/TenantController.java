package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.PropertyLandlordDTO;
import com.tres_m.dto.TenantDTO;
import com.tres_m.entity.Person;
import com.tres_m.entity.Property;
import com.tres_m.entity.PropertyLandlord;
import com.tres_m.entity.Tenant;
import com.tres_m.entity.User;
import com.tres_m.services.*;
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
@Controller(RESTAPIMapping.TENANT)
public class TenantController {

    @Inject
    private TenantService tenantService;

    @Inject
    private PropertyService propertyService;

    @Inject
    private PropertyLandlordService landlordService;

    @Inject
    private PersonService personService;

    @Inject
    private UserService userService;

    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);

    @Get
    public HttpResponse<?> listByProperty(@QueryValue("propertyUuid") String propertyUuid, Pageable pageable) {
        Property property = propertyService.findByUuid(propertyUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));
        Page<Tenant> tenants = tenantService.findAllByProperty(property, pageable);

        String message = tenants.getTotalSize() == 0
                ? "Sem dados para esta pesquisa"
                : "Dados encontrados";


        List<TenantDTO> dtos = tenants.getContent().stream()
                .map(TenantDTO::new)
                .toList();

        return HttpResponse.ok(
                PaginatedResponse.of(
                        dtos,
                        tenants.getTotalSize(),
                        tenants.getPageable(),
                        message
                )
        );
    }

    @Get("/by-person-and-complex")
    public HttpResponse<?> findTenantsByPersonAndComplex(
            @QueryValue String personUuid,
            @QueryValue String complexUuid,
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "2000") int size
    ) {
        LOG.info("📥 Recebido GET tenants personUuid={} complexUuid={} page={} size={}",
                personUuid, complexUuid, page, size);

        Pageable pageable = Pageable.from(page, size);

        Page<Tenant> tenants =
                tenantService.findTenantsByPersonAndComplex(personUuid, complexUuid, pageable);

        List<TenantDTO> dtos = tenants.getContent()
                .stream()
                .map(TenantDTO::new)
                .toList();

        return HttpResponse.ok(
                PaginatedResponse.of(
                        dtos,
                        tenants.getTotalSize(),
                        tenants.getPageable(),
                        "OK"
                )
        );
    }


    @Get("/{uuid}")
    public HttpResponse<?> findByUuid(@PathVariable String uuid) {
        Tenant tenant = tenantService.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Morador não encontrado"));
        return HttpResponse.ok(SuccessResponse.of("Morador encontrado com sucesso", new TenantDTO(tenant)));
    }

    @Post
    public HttpResponse<?> create(@Body TenantDTO dto, Authentication auth) {
        String userUuid = (String) auth.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Property property = propertyService.findByUuid(dto.getProperty().getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));

        Person person = personService.findByUuid(dto.getPerson().getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));

        PropertyLandlord landlord = null;
        if (dto.getLandlord() != null && dto.getLandlord().getUuid() != null) {
            landlord = landlordService.findByUuid(dto.getLandlord().getUuid())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Proprietário não encontrado"));
        }

        Tenant responsable = null;
        if (dto.getTenantResponsable() != null && dto.getTenantResponsable().getUuid() != null) {
            responsable = tenantService.findByUuid(dto.getTenantResponsable().getUuid())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Responsável não encontrado"));
        }

        Tenant tenant = new Tenant();

        tenant.setIsResponsible(dto.getIsResponsible());
        tenant.setStartDate(dto.getStartDate());
        tenant.setEndDate(dto.getEndDate());

        Tenant created = tenantService.create(tenant, property, person, landlord, responsable, user);
        return HttpResponse.created(SuccessResponse.of("Morador criado com sucesso", new TenantDTO(created)));
    }

    @Put
    public HttpResponse<?> update(@Body TenantDTO dto, Authentication auth) {
        String userUuid = (String) auth.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Tenant updated = tenantService.update(dto, user);
        return HttpResponse.ok(SuccessResponse.of("Morador atualizado com sucesso", new TenantDTO(updated)));
    }

    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        tenantService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.messageOnly("Morador removido com sucesso"));
    }
}
