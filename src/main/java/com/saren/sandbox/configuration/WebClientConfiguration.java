package com.saren.sandbox.configuration;

import com.saren.sandbox.configuration.filter.SandboxAuthorizationHeaderFilter;
import com.saren.sandbox.configuration.interceptor.SandboxAuthorizationInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class WebClientConfiguration {

    @Value("${jsonplaceholder.baseurl}")
    private String jsonPlaceholderBaseUrl;

    @Bean
    protected WebClient jsonplaceholderWebClient() {
        return WebClient.builder()
                .baseUrl(jsonPlaceholderBaseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                //.defaultHeader("X-API-KEY", jsonplaceholderApiKey)
                //.filter(SandboxAuthorizationHeaderFilter.addTokenHeader)
                .build();
    }

//  @Value("${sandbox.baseUrl}")
//  private String baseUrl;
//
//  @Bean
//  protected WebClient otherRestserviceWebClient() {
//    return WebClient.builder()
//            .baseUrl(baseUrl)
//            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
//            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
//            .filter(SandboxAuthorizationHeaderFilter.addTokenHeader)
//            .build();
//  }
}
