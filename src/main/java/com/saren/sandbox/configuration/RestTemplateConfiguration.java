package com.saren.sandbox.configuration;

import com.saren.sandbox.configuration.interceptor.SandboxAuthorizationInterceptor;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@RequiredArgsConstructor
public class RestTemplateConfiguration {

  private BufferingClientHttpRequestFactory bufferingClientHttpRequestFactory() {
    return new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory());
  }

  @Bean
  public RestTemplate restTemplate() {
    return new RestTemplateBuilder()
        .requestFactory(this::bufferingClientHttpRequestFactory)
        .additionalInterceptors(
                new SandboxAuthorizationInterceptor()
        )
        .build();
  }
}
