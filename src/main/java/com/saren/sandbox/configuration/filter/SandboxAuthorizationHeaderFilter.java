package com.saren.sandbox.configuration.filter;

import com.saren.sandbox.configuration.BearerAuthTokenProvider;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SandboxAuthorizationHeaderFilter {

    private final BearerAuthTokenProvider tokenProvider;
    private static BearerAuthTokenProvider staticTokenProvider;

    @PostConstruct
    public void init() { // workaround for autowiering when addTokenHeader is static
        staticTokenProvider = tokenProvider;
    }

    public static ExchangeFilterFunction addTokenHeader = (clientRequest, nextFilter) -> {
        Optional<String> token = staticTokenProvider.getTokenValue();
        return token.isPresent() ?
                nextFilter.exchange(ClientRequest.from(clientRequest).header("Authorization", new String[]{"Bearer " + (String)token.get()}).build()) :
                nextFilter.exchange(clientRequest);
    };
}
