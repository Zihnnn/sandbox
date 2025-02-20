package com.saren.sandbox.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BearerAuthTokenProvider {

    public Optional<String> getTokenValue() {
        return getTokenValueFromSecurityContext();
    }

    private static Optional<String> getTokenValueFromSecurityContext() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (Objects.isNull(authentication)) {
                //Security context does not contain an Authentication
                return Optional.empty();
            } else {
                //Authentication provided by Security Context is not of a supported class
                return Optional.empty();
            }
        } catch (NullPointerException | ClassCastException var1) {
            //@TODO error handling
            throw var1;
        }
    }
}
