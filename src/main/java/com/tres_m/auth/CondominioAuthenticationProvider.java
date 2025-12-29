package com.tres_m.auth;


import com.tres_m.entity.User;
import com.tres_m.entity.UserRole;
import com.tres_m.services.UserService;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.order.Ordered;
import io.micronaut.security.authentication.AuthenticationException;
import io.micronaut.security.authentication.AuthenticationFailed;
import io.micronaut.security.authentication.AuthenticationRequest;
import io.micronaut.security.authentication.AuthenticationResponse;
import io.micronaut.security.authentication.provider.ReactiveAuthenticationProvider;
import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import jakarta.inject.Singleton;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Singleton
public class CondominioAuthenticationProvider implements ReactiveAuthenticationProvider, Ordered {

    private static final Logger LOG = LoggerFactory.getLogger(CondominioAuthenticationProvider.class);

    private final UserService userService;

    public CondominioAuthenticationProvider(UserService userService) {
        this.userService = userService;
    }

    @Override
    public @NonNull Publisher<AuthenticationResponse> authenticate(Object requestContext, @NonNull AuthenticationRequest authenticationRequest) {
        final String identity = (String) authenticationRequest.getIdentity();
        final String secret = (String) authenticationRequest.getSecret();

        LOG.debug("User '{}' is attempting to authenticate...", identity);

        return Flowable.create(emitter -> {
            Optional<User> possibleUser = userService.getByUserName(identity);

            if (possibleUser.isEmpty()) {
                LOG.warn("No user found for username '{}'", identity);
                emitter.onError(new AuthenticationException(new AuthenticationFailed("Utilizador ou senha inválida!")));
                return;
            }

            User user = possibleUser.get();

            String encryptedInputPassword = Utilities.encryptPassword(secret, user.getSalt());

            if (!encryptedInputPassword.trim().equals(user.getPassword().trim())) {
                LOG.warn("Password mismatch for user '{}'", identity);
                emitter.onError(new AuthenticationException(new AuthenticationFailed("Utilizador ou senha inválida!")));
                return;
            }

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("userUuid", user.getUuid());

            List<String> roles = extractRoles(user);

            LOG.info("User '{}' authenticated successfully with roles {}", identity, roles);
            emitter.onNext(AuthenticationResponse.success(identity, roles, attributes));
            emitter.onComplete();

        }, BackpressureStrategy.ERROR);
    }



    private List<String> extractRoles(User user) {
        List<String> roles = new ArrayList<>();
        if (user.getUserGroupRoles() != null) {
            for (UserRole userRole : user.getUserGroupRoles()) {
                if (userRole.getRole() != null && userRole.getRole().getName() != null) {
                    roles.add(userRole.getRole().getName());
                }
            }
        }
        return roles;
    }

    @Override
    public int getOrder() {
        return 0; // prioridade padrão
    }

}
