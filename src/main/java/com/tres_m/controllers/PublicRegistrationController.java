package com.tres_m.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.tres_m.dto.ComplexDTO;
import com.tres_m.dto.RegisterComplexRequestDTO;
import com.tres_m.dto.RegisterComplexResponse;
import com.tres_m.dto.UserDTO;
import com.tres_m.entity.Complex;
import com.tres_m.entity.User;
import com.tres_m.entity.UserComplex;
import com.tres_m.services.ComplexService;
import com.tres_m.services.PersonService;
import com.tres_m.services.UserComplexService;
import com.tres_m.services.UserService;
import com.tres_m.util.DateUtils;
import com.tres_m.util.Utilities;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import jakarta.inject.Inject;

@Controller("/public")
public class PublicRegistrationController {

    @Inject
    UserService userService;
    @Inject
    PersonService personService;
    @Inject
    ComplexService complexService;
    @Inject
    UserComplexService userComplexService;

    @Secured(SecurityRule.IS_ANONYMOUS)
    @Post("/register-complex")
    public HttpResponse<?> register(@Body RegisterComplexRequestDTO dto) throws JsonProcessingException {

        // Criar User (Administrador)
        User user = new User();
        user.setStatus("ACTIVE");
//        user.setUsername(dto.get);
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setBirthdate(dto.getBirthdate());
        user.setPhone(dto.getPhone());
        user = userService.create(user);

        // Criar Condomínio
        Complex complex = new Complex();
        complex.setComplexName(dto.getComplexName());
        complex.setComplexShortName(dto.getComplexShortName());
        complex.setComplexAddress(dto.getComplexAddress());
        complex.setBairroOuLocalidade(dto.getBairroOuLocalidade());
        complex.setCreatedBy(user.getUuid()); // opcional: liga admin ao condomínio

        complex = complexService.create(complex, user);

        // Cria a associação UserComplex
        UserComplex userComplex = new UserComplex();
        userComplex.setUser(user);
        userComplex.setComplex(complex);
        userComplex.setUuid(Utilities.generateUUID());
        userComplex.setCreatedAt(DateUtils.getCurrentDate());
        userComplex.setCreatedBy(user.getUuid());

        userComplexService.create(userComplex);

        return HttpResponse.ok(new RegisterComplexResponse("SUCCESS", new UserDTO(user), new ComplexDTO(complex)));
    }
}

