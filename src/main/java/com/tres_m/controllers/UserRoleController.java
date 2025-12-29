package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.error.PddAPIError;
import com.tres_m.entity.UserRole;
import com.tres_m.services.UserRoleService;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller(RESTAPIMapping.USER_ROLE_CONTROLLER)
@Tag(name = "UserServiceRole", description = "API para gerenciar UserServiceRoles")
public class UserRoleController {

    @Inject
    private UserRoleService userService;

    private static final Logger LOG = LoggerFactory.getLogger(UserRoleController.class);

    @Operation(summary = "Listar todos os UserRoles com paginação")
    @ApiResponse(responseCode = "200", description = "Lista obtida com sucesso")
    @Get("/")
    public HttpResponse<?> listAll(@Nullable Pageable pageable) {
        try {
            List<UserRole> page = userService.findAll(pageable);
            return HttpResponse.ok(page);
        } catch (Exception e) {
            LOG.error("Erro ao listar UserRoles", e);
            return HttpResponse.badRequest().body(new PddAPIError(HttpStatus.BAD_REQUEST.getCode(), e.getMessage()));
        }
    }

//    @Operation(summary = "Buscar UserRole pelo ID")
//    @ApiResponse(responseCode = "200", description = "UserRole encontrado")
//    @ApiResponse(responseCode = "404", description = "UserRole não encontrado")
//    @Get("/{uuid}")
//    public HttpResponse<?> findById(@NonNull @PathVariable String uuid) {
//        try {
//            Optional<UserRole> opt = userService.findByUuid(uuid);
//            return opt.map(userServiceRole -> HttpResponse.ok(new UserRole(userServiceRole)))
//                    .orElse(HttpResponse.notFound());
//        } catch (Exception e) {
//            LOG.error("Erro ao buscar UserRole por ID", e);
//            return HttpResponse.badRequest().body(new PddAPIError(HttpStatus.BAD_REQUEST.getCode(), e.getMessage()));
//        }
//    }

    @Operation(summary = "Deletar UserRole pelo UUID")
    @ApiResponse(responseCode = "200", description = "UserRole deletado com sucesso")
    @ApiResponse(responseCode = "404", description = "UserRole não encontrado")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@NonNull @PathVariable String uuid) {
        try {
            Optional<UserRole> opt = userService.findByUuid(uuid);
            if (opt.isPresent()) {
                userService.delete(uuid);
                LOG.info("UserRole deletado: {}", uuid);
                return HttpResponse.ok();
            } else {
                return HttpResponse.notFound();
            }
        } catch (Exception e) {
            LOG.error("Erro ao deletar UserRole", e);
            return HttpResponse.badRequest().body(new PddAPIError(HttpStatus.BAD_REQUEST.getCode(), e.getMessage()));
        }
    }
}

