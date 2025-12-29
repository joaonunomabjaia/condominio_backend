package com.tres_m.controllers;

import com.tres_m.api.RESTAPIMapping;
import com.tres_m.api.response.PaginatedResponse;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.ComplexBlockDTO;
import com.tres_m.dto.ComplexBlockRegisterRequestDTO;
import com.tres_m.entity.Complex;
import com.tres_m.entity.ComplexBlock;
import com.tres_m.entity.User;
import com.tres_m.enums.BlockType;
import com.tres_m.services.ComplexBlockService;
import com.tres_m.services.ComplexService;
import com.tres_m.services.PropertyService;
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
@Controller(RESTAPIMapping.COMPLEX_BLOCK)
@Tag(name = "ComplexBlock", description = "API for managing blocks within a complex")
public class ComplexBlockController {

    @Inject
    private ComplexBlockService blockService;

    @Inject
    private ComplexService complexService;

    @Inject
    private UserService userService;
    @Inject
    private PropertyService propertyService;

    // ------------------------------------------------------------
    // GET BLOCKS BY COMPLEX (Paginated)
    // ------------------------------------------------------------
    @Operation(summary = "Get all blocks for a complex")
    @Get("/{complexUuid}/complex")
    public HttpResponse<?> getByComplex(@PathVariable String complexUuid,
                                        @Nullable Pageable pageable) {

        Complex complex = complexService.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Complexo não encontrado"));

        var page = blockService.findByComplex(complex, pageable);

        List<ComplexBlockDTO> dtos = page.getContent().stream()
                .map(ComplexBlockDTO::new)
                .toList();

        String message = page.getTotalSize() == 0
                ? "Sem blocos para este complexo"
                : "Blocos encontrados";

        return HttpResponse.ok(
                PaginatedResponse.of(
                        dtos,
                        page.getTotalSize(),
                        page.getPageable(),
                        message
                )
        );
    }

    // ------------------------------------------------------------
    // GET BLOCK BY UUID
    // ------------------------------------------------------------
    @Operation(summary = "Get block details by UUID")
    @Get("/{uuid}")
    public HttpResponse<?> findByUuid(@PathVariable String uuid) {
        ComplexBlock block = blockService.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Bloco não encontrado"));

        return HttpResponse.ok(
                SuccessResponse.of("Bloco encontrado", new ComplexBlockDTO(block))
        );
    }

    // ------------------------------------------------------------
    // CREATE BLOCK
    // ------------------------------------------------------------
    @Operation(summary = "Create a new block in a complex")
    @Post("/")
    public HttpResponse<?> create(@Body ComplexBlockRegisterRequestDTO dto,
                                  Authentication authentication) {

        String userUuid = (String) authentication.getAttributes().get("userUuid");

        User user = userService.getByUuid(userUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Complex complex = complexService.findByUuid(dto.getComplexUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Complexo não encontrado"));

        ComplexBlock block = new ComplexBlock();
        block.setComplex(complex);
        block.setBlockName(dto.getBlockName());
        block.setQuantUnits(dto.getQuantUnits());
        block.setBlockType(BlockType.valueOf(dto.getBlockType()));

        ComplexBlock createdComplexBlock = blockService.create(block, complex, user);

        propertyService.createPropertiesOfBlock(dto, complex, block, user); // Vao ser criadas unidades depondendo da quantidade informada

        return HttpResponse.created(
                SuccessResponse.of("Bloco criado com sucesso", new ComplexBlockDTO(createdComplexBlock))
        );
    }

    // ------------------------------------------------------------
    // UPDATE BLOCK
    // ------------------------------------------------------------
//    @Operation(summary = "Update an existing block")
//    @Put("/{uuid}")
//    public HttpResponse<?> update(@PathVariable String uuid,
//                                  @Body ComplexBlockDTO dto,
//                                  Authentication authentication) {
//
//        String userUuid = (String) authentication.getAttributes().get("userUuid");
//
//        User user = userService.getByUuid(userUuid)
//                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
//
//        ComplexBlock existing = blockService.findByUuid(uuid)
//                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Bloco não encontrado"));
//
//        // duplicado?
//        blockService.getRepository()
//                .findByComplexUuidAndBlockName(existing.getComplex().getUuid(), dto.getBlockName())
//                .ifPresent(b -> {
//                    if (!b.getUuid().equals(uuid)) {
//                        throw new HttpStatusException(HttpStatus.CONFLICT,
//                                "Já existe um bloco com este nome neste complexo.");
//                    }
//                });
//
//        existing.setBlockName(dto.getBlockName());
//        existing.setQuantUnits(dto.getQuantUnits());
//        existing.setBlockType(dto.getBlockType());
//        existing.setBlockStatus(dto.getBlockStatus());
//
//        existing.setUpdatedBy(user.getUuid());
//        existing.setUpdatedAt(com.tres_m.util.DateUtils.getCurrentDate());
//
//        ComplexBlock updated = blockService.getRepository().update(existing);
//
//        return HttpResponse.ok(
//                SuccessResponse.of("Bloco atualizado com sucesso", new ComplexBlockDTO(updated))
//        );
//    }

    // ------------------------------------------------------------
    // DELETE BLOCK
    // ------------------------------------------------------------
    @Operation(summary = "Delete a block")
    @Delete("/{uuid}")
    public HttpResponse<?> delete(@PathVariable String uuid) {
        blockService.delete(uuid);
        return HttpResponse.ok(SuccessResponse.of("Bloco removido com sucesso", null));
    }

}
