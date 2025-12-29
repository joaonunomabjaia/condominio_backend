package com.tres_m.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.tres_m.api.response.SuccessResponse;
import com.tres_m.dto.UserDTO;
import com.tres_m.entity.User;
import com.tres_m.repositories.UserRepository;
import com.tres_m.services.UserService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.*;
import io.micronaut.http.multipart.CompletedFileUpload;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.Optional;

@Controller("/users")
public class UserController {
    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @Secured(SecurityRule.IS_AUTHENTICATED)
    @Get("/{uuid}")
    public HttpResponse<User> getUserByUuid(String uuid) {
        return userService.findByUuid(uuid)
                .map(HttpResponse::ok)
                .orElse(HttpResponse.notFound());
    }

//    @Secured(SecurityRule.IS_ANONYMOUS)
//    @Post
//    public HttpResponse<?> createUser(@Body UserDTO userDTO) throws JsonProcessingException {
//        User created = userService.create(new User(userDTO));
//        return HttpResponse.created(SuccessResponse.of("Utilizador criado com sucesso", created.getUuid()));
//    }

    @Secured(SecurityRule.IS_AUTHENTICATED)
    @Put
    public HttpResponse<?> updateUser(@Body UserDTO userDTO) throws JsonProcessingException {
        User created = userService.update(userDTO);
        return HttpResponse.ok(SuccessResponse.of("Utilizador actualizado com sucesso", created.getUuid()));
    }

    @Secured(SecurityRule.IS_ANONYMOUS)
    @Operation(summary = "Upload da foto de perfil", description = "Upload da foto de perfil")
    @ApiResponse(responseCode = "200", description = "Upload da foto de perfil concluído com sucesso")
    @Post(uri = "/uploadperfil", consumes = MediaType.MULTIPART_FORM_DATA)
    public HttpResponse<?> uploadProfilePicture(@Part("uuid") String uuid, @Part("picture") CompletedFileUpload picture,
            Authentication authentication) {
        try {
            if (picture == null || picture.getFilename() == null) {
                return HttpResponse.badRequest("Nenhuma imagem fornecida.");
            }

            // Verifica se o usuário existe antes de continuar
            User user = userService.findByUuid(uuid).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

            // Faz o upload da imagem
            String imageUrl = userService.uploadPerfil(user, picture);

            return HttpResponse.ok(imageUrl);
        } catch (Exception e) {
            return HttpResponse.serverError("Erro ao enviar imagem: " + e.getMessage());
        }
    }

    @Secured(SecurityRule.IS_AUTHENTICATED)
    @Get("/{username}/username")
    public HttpResponse<?> getUserByUsername(String username) {
        Optional<User> optional = userRepository.findByUsername(username);

        return optional.map(user -> {
            UserDTO dto = new UserDTO(user);
            dto.setPassword(null);
            dto.setSalt(null);
            return HttpResponse.ok(SuccessResponse.of(
                    "Usuario encontrado com sucesso", dto));
        }).orElse(HttpResponse.notFound());

    }

    @Secured(SecurityRule.IS_AUTHENTICATED)
    @Get(value = "/{userUuid/profile-photo")
    public HttpResponse<?> getPerfilImage(@PathVariable String userUuid) {
        return userRepository.findByUuid(userUuid)
                .map(user -> {
                    byte[] imagem = user.getProfileImage();
                    if (imagem == null || imagem.length == 0) {
                        return HttpResponse.notFound();
                    }
                    return HttpResponse.ok(imagem);
                })
                .orElse(HttpResponse.notFound());
    }

}
