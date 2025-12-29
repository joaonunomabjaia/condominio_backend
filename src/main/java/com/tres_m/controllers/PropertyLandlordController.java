package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.PropertyLandlordDTO;
import com.tres_m.entity.Property;
import com.tres_m.entity.PropertyLandlord;
import com.tres_m.entity.User;
import com.tres_m.services.ComplexCodeService;
import com.tres_m.services.PropertyLandlordService;
import com.tres_m.services.PropertyService;
import com.tres_m.services.UserService;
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
@Controller(RESTAPIMapping.PROPERTY_LANDLORD)
public class PropertyLandlordController {

    @Inject
    private PropertyLandlordService landlordService;

    @Inject
    private PropertyService propertyService;

    @Inject
    private UserService userService;

    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);

    @Get
    public HttpResponse<?> listByProperty(@QueryValue("propertyUuid") String propertyUuid, Pageable pageable) {
        Property property = propertyService.findByUuid(propertyUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));
        Page<PropertyLandlord> landlords = landlordService.findAllByProperty(property, pageable);

        String message = landlords.getTotalSize() == 0
                ? "Sem dados para esta pesquisa"
                : "Dados encontrados";


        List<PropertyLandlordDTO> dtos = landlords.getContent().stream()
                .map(PropertyLandlordDTO::new)
                .toList();

        return HttpResponse.ok(
                PaginatedResponse.of(
                        dtos,
                        landlords.getTotalSize(),
                        landlords.getPageable(),
                        message
                )
        );
    }

    @Get("/by-user-and-complex")
    public HttpResponse<?> findLandlordsByUserAndComplex(
            @QueryValue String userUuid,
            @QueryValue String complexUuid,
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "2000") int size
    ) {
        LOG.info("📥 Recebido GET landlords userUuid={} complexUuid={} page={} size={}",
                userUuid, complexUuid, page, size);

        Pageable pageable = Pageable.from(page, size);

        Page<PropertyLandlord> landlords =
                landlordService.findLandlordsByUserAndComplex(userUuid, complexUuid, pageable);

        List<PropertyLandlordDTO> dtos = landlords.getContent()
                .stream()
                .map(PropertyLandlordDTO::new)
                .toList();

        return HttpResponse.ok(
                PaginatedResponse.of(
                        dtos,
                        landlords.getTotalSize(),
                        landlords.getPageable(),
                        "OK"
                )
        );
    }


    @Get("/{uuid}")
    public HttpResponse<?> findByUuid(@PathVariable String uuid) {
        PropertyLandlord landlord = landlordService.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Proprietário não encontrado"));
        return HttpResponse.ok(SuccessResponse.of("Proprietário encontrado com sucesso", new PropertyLandlordDTO(landlord)));
    }

    @Post
    public HttpResponse<?> create(@Body PropertyLandlordDTO dto, Authentication auth) {
        String userUuid = (String) auth.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Property property = propertyService.findByUuid(dto.getProperty().getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));
        PropertyLandlord propertyLandlord = new PropertyLandlord();


        propertyLandlord.setIsResident(dto.getIsResident());
        propertyLandlord.setOwnershipPercentage(dto.getOwnershipPercentage());

        PropertyLandlord created = landlordService.create(propertyLandlord, property, user);
        return HttpResponse.created(SuccessResponse.of("Proprietário criado com sucesso", new PropertyLandlordDTO(created)));
    }

    @Put
    public HttpResponse<?> update(@Body PropertyLandlordDTO dto, Authentication auth) {
        String userUuid = (String) auth.getAttributes().get("userUuid");
        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        PropertyLandlord updated = landlordService.update(dto, user);
        return HttpResponse.ok(SuccessResponse.of("Proprietário atualizado com sucesso", new PropertyLandlordDTO(updated)));
    }

    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        landlordService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.messageOnly("Proprietário removido com sucesso"));
    }
}
