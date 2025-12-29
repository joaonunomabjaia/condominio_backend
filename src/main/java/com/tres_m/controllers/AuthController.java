package com.tres_m.controllers;
import com.tres_m.base.BaseController;
import com.tres_m.repositories.UserRepository;
import com.tres_m.services.UserService;
import io.micronaut.http.annotation.*;
import io.micronaut.security.token.jwt.generator.JwtTokenGenerator;
import jakarta.inject.Inject;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller("/auth")
public class AuthController extends BaseController {

    @Inject
    private UserService userService;

    @Inject
    private PasswordEncoder passwordEncoder;

    @Inject
    private JwtTokenGenerator jwtTokenGenerator;
    @Inject
    private UserRepository userRepository;

//    @Secured(SecurityRule.IS_ANONYMOUS)
//    @Operation(summary = "Save User to database")
//    @ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON))
//    @Tag(name = "User")
//    @Post("/register")
//    public HttpResponse<?> register(@Body UserRegisterDTO userRegisterDTO) {
//        if (userService.existsByEmail(userRegisterDTO.getEmail())) {
//            return HttpResponse.badRequest(new ErrorResponse("O E-mail já existe."));
//
//        }
//        if (userService.existsByUserName(userRegisterDTO.getUsername())) {
//            return HttpResponse.badRequest(new ErrorResponse("O nome de usuário já existe."));
//        }
//
//        User userResp = userService.save(userRegisterDTO);
//        if (userResp.getId() == null) {
//            return HttpResponse.notFound();
//        }
//        return HttpResponse.created(new UserDTO(userResp));
//    }

//    @Secured(SecurityRule.IS_ANONYMOUS)
//    @Post("/forgot-password")
//    public HttpResponse<?> forgotPassword(@Body ForgotPasswordRequestDTO request) {
//        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
//        if (userOpt.isEmpty()) {
//            return HttpResponse.ok(); // não revela se o email existe
//        }
//
//        String token = UUID.randomUUID().toString();
//        userService.saveResetToken(request.getEmail(), token);
//
//        String resetLink = "https://openc.co.mz/reset-password?token=" + token;
//        emailService.sendResetLink(request.getEmail(), resetLink); // <-- Seu serviço de email
//
//        return HttpResponse.ok();
//    }
//
//    @Secured(SecurityRule.IS_ANONYMOUS)
//    @Put("/reset-password")
//    public HttpResponse<?> resetPassword(@Body ResetPasswordRequestDTO request) {
//        Optional<User> userOpt = userService.findByResetToken(request.getToken());
//        if (userOpt.isEmpty()) {
//            return HttpResponse.unauthorized();
//        }
//
//        User user = userOpt.get();
//        String hashedPassword = passwordEncoder.encode(request.getNewPassword());
//        userService.updatePassword(user.getId(), hashedPassword);
//        userService.clearResetToken(user.getId());
//
//        return HttpResponse.ok("Senha redefinida com sucesso.");
//    }



//    @Secured(SecurityRule.IS_AUTHENTICATED)
//    @Put("/update")
//    public HttpResponse<?> update(@Body UserRegisterDTO userRegisterDTO) {
//        if (userRegisterDTO.getId() == null) {
//            return HttpResponse.badRequest("ID do usuário é obrigatório para atualização.");
//        }
//
//        if (userService.existsByEmailOnUpdate(userRegisterDTO.getEmail(), userRegisterDTO.getId()) ) {
//            return HttpResponse.badRequest("E-mail já cadastrado.");
//        }
//        if (userService.existsByUserNameOnUpdate(userRegisterDTO.getUsername(), userRegisterDTO.getId())) {
//            return HttpResponse.badRequest("Nome de usuario já cadastrado.");
//        }
//
//        User updatedUser = userService.update(userRegisterDTO);
//
//        if (updatedUser.getId() == null) {
//            return HttpResponse.notFound("Usuário não encontrado.");
//        }
//
//        return HttpResponse.ok(updatedUser);
//    }
//
//
//    @Post("/refresh")
//    public HttpResponse<?> refresh(@Body Map<String, String> body) {
//        String refreshToken = body.get("refreshToken");
//
//        Optional<User> userOpt = userService.findByRefreshToken(refreshToken);
//        if (userOpt.isPresent()) {
//            User user = userOpt.get();
//
//            Map<String, Object> claims = new HashMap<>();
//            claims.put("userId", user.getId());
//            claims.put("sub", user.getUsername());
//            claims.put("type", user.getType());
//            claims.put("exp", Instant.now().plus(15, ChronoUnit.MINUTES).getEpochSecond());
//
//            Optional<String> newAccessToken = jwtTokenGenerator.generateToken(claims);
//
//            Map<String, Object> response = new HashMap<>();
//            newAccessToken.ifPresent(s -> response.put("token", s));
//            response.put("user", new UserDTO(user));
//
//            return HttpResponse.ok(response);
//        }
//
//        return HttpResponse.unauthorized();
//    }
//
//
//
//
//    @Post("/login")
//    public HttpResponse<?> login(@Body UserLoginDTO userLoginDTO) {
//        Optional<User> userOpt = userService.findByUserName(userLoginDTO.getUsername().trim());
//
//
//        if (userOpt.isPresent() && passwordEncoder.matches(userLoginDTO.getPassword(), userOpt.get().getPassword())) {
//            User user = userOpt.get();
//
//            // Access Token
//            Map<String, Object> claims = new HashMap<>();
//            claims.put("userId", user.getId());
//            claims.put("sub", user.getUsername());
//            claims.put("type", user.getType());
//            claims.put("exp", Instant.now().plus(15, ChronoUnit.MINUTES).getEpochSecond());
//            Optional<String> accessToken = jwtTokenGenerator.generateToken(claims);
//
//            // Refresh Token (você pode usar JWT ou UUID aleatório)
//            String refreshToken = UUID.randomUUID().toString();
//            userService.saveRefreshToken(user.getId(), refreshToken); // Armazena o token
//
//            Map<String, Object> response = new HashMap<>();
//            accessToken.ifPresent(s -> response.put("token", s));
//            response.put("refreshToken", refreshToken);
//            response.put("user", new UserDTO(user));
//
//            return HttpResponse.ok(response);
//        }
//
//        return HttpResponse.unauthorized();
//    }

}
