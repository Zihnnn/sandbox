package com.saren.sandbox.connector;

import com.saren.sandbox.domain.otherrestservice.CommentDTO;
import com.saren.sandbox.domain.otherrestservice.PostDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JsonplaceholderConnector {

  private static final String getPostEndpoint = "/posts/{postId}";
  private static final String getCommentsEndpoint = "/posts/{postId}/comments";
  private final WebClient jsonplaceholderWebClient;

  public Mono<PostDTO> getPost(int postId) {
    try {
      ParameterizedTypeReference<PostDTO> localVarReturnType = new ParameterizedTypeReference<>() {};
      return jsonplaceholderWebClient
        .method(HttpMethod.GET)
        .uri(builder -> builder
          .path(getPostEndpoint)
          .build(postId))
        .retrieve()
        .bodyToMono(localVarReturnType);
    } catch (WebClientResponseException ex) {
      //@TODO Handle errors
      throw ex;
    }
  }

  public Mono<List<CommentDTO>> getComments(int postId) {
    try {
      ParameterizedTypeReference<List<CommentDTO>> localVarReturnType = new ParameterizedTypeReference<>() {};
      return jsonplaceholderWebClient
              .method(HttpMethod.GET)
              .uri(builder -> builder
                      .path(getCommentsEndpoint)
                      .build(postId))
              .retrieve()
              .bodyToMono(localVarReturnType);
    } catch (WebClientResponseException ex) {
      //@TODO Handle errors
      throw ex;
    }
  }
}
