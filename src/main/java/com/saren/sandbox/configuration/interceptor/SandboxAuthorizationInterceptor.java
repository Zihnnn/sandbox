package com.saren.sandbox.configuration.interceptor;

import com.saren.sandbox.configuration.BearerAuthTokenProvider;
import com.saren.sandbox.configuration.exception.SandboxInterceptorException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SandboxAuthorizationInterceptor implements ClientHttpRequestInterceptor {

    private BearerAuthTokenProvider tokenProvider;

    @Override
    public ClientHttpResponse intercept(HttpRequest request,
                                        byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
        Optional<String> token = tokenProvider.getTokenValue();

        try {
            token.ifPresent((t) -> {
                request.getHeaders().setBearerAuth(t); // set bearer token for HttpRequest made with RestTemplate
            });
            return execution.execute(request, body);
        } catch (RuntimeException var7) {
            throw new SandboxInterceptorException("Unable to set Authentication header for outgoing request. Token value was '" + (String)token.orElse("<absent>") + "'.", var7);
        }
    }


}
