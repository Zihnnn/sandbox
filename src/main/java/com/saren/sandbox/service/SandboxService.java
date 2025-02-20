package com.saren.sandbox.service;

import com.saren.sandbox.connector.JsonplaceholderConnector;
import com.saren.sandbox.domain.otherrestservice.CommentDTO;
import com.saren.sandbox.domain.otherrestservice.PostDTO;
import com.saren.sandbox.helper.EanHelper;
import com.saren.sandbox.helper.ExceptionHelper;
import com.saren.sandbox.service.request.EanRequestBody;
import com.saren.sandbox.service.request.SandboxRequestBody;
import com.saren.sandbox.service.response.EanResponseBody;
import com.saren.sandbox.service.response.SandboxResponseBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/sandbox")
@Tag(name = "Sandbox", description = "Sandbox APIs")
public class SandboxService {

  @NonNull
  JsonplaceholderConnector jsonplaceholderConnector;
  @NonNull
  EanHelper eanHelper;
  @NonNull
  ExceptionHelper exceptionHelper;


//  @Operation(summary = "Post",
//          description = "Post with RequestBody",
//          security = { @SecurityRequirement(name = "api-key") })
//  @ApiResponses(value = {
//          @ApiResponse(responseCode = "200", description = "Successful operation",
//                  content = @Content(schema = @Schema(oneOf = {String.class})))
//  })
//  @PostMapping(path = "/post")
//  public ResponseEntity<SandboxResponseBody> sandboxPost(
//          @RequestBody SandboxRequestBody addUserRequest
//  ) {
//    return ResponseEntity.ok().body(new SandboxResponseBody());
//  }
//
//  // /get/{pathVariable}?requestParam1=something&requestParam2=somethingelse
//  @Operation(summary = "Get",
//          description = "Get with RequestParam",
//          security = { @SecurityRequirement(name = "api-key") })
//  @ApiResponses(value = {
//          @ApiResponse(responseCode = "200", description = "Successful operation",
//                  content = @Content(schema = @Schema(oneOf = {String.class})))
//  })
//  @GetMapping(path = "/get/{pathVariable}")
//  public ResponseEntity<SandboxResponseBody> sandboxGet(
//          @PathVariable String pathVariable,
//          @RequestParam(value = "requestParam1", required = false, defaultValue = "nothing") String requestParam1,
//          @RequestParam(value = "requestParam2", required = false, defaultValue = "nothing") String requestParam2
//  ) {
//    return ResponseEntity.ok().build();
//  }


  @Operation(summary = "Validate EAN number",
          description = "Validates an EAN number to determine if it's valid",
          security = { @SecurityRequirement(name = "api-key") })
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Successful operation",
                  content = @Content(schema = @Schema(oneOf = {String.class})))
  })
  @PostMapping(path = "/ean/valid")
  public ResponseEntity<EanResponseBody> postSecuredIsValidEan(
          @Parameter(description = "EAN number to validate", required = true)
          @RequestBody EanRequestBody requestBody
  ) {
    EanResponseBody response = EanResponseBody.builder()
            .ean1(String.format(eanHelper.isValidEan(requestBody.getEan1()) ? "ean %s is valid" : "ean %s is not valid", requestBody.getEan1()))
            .ean2(String.format(eanHelper.isValidEan(requestBody.getEan2()) ? "ean %s is valid" : "ean %s is not valid", requestBody.getEan2()))
            .build();
    return ResponseEntity.ok().body(response);
  }

  @Operation(summary = "Validate EAN number",
          description = "Validates an EAN number to determine if it's valid",
          security = { @SecurityRequirement(name = "api-key") })
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Successful operation",
                  content = @Content(schema = @Schema(oneOf = {String.class})))
  })
  @GetMapping(path = "/ean/valid")
  public ResponseEntity<String> getSecuredIsValidEan(
          @Parameter(description = "EAN number to validate", required = true)
          @RequestParam(value = "ean") String ean
  ) {
    String response = String.format(eanHelper.isValidEan(ean) ? "ean %s is valid" : "ean %s is not valid", ean);
    return ResponseEntity.ok().body(response);
  }

  @Operation(summary = "Validate EAN number",
          description = "Validates an EAN number to determine if it's valid")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Successful operation",
                  content = @Content(schema = @Schema(oneOf = {String.class})))
  })
  @GetMapping(path = "/unsecured/ean/valid")
  public ResponseEntity<String> getUnsecuredIsValidEan(
          @Parameter(description = "EAN number to validate", required = true)
          @RequestParam(value = "ean") String ean
  ) {
    String response = String.format(eanHelper.isValidEan(ean) ? "ean %s is valid" : "ean %s is not valid", ean);
    return ResponseEntity.ok().body(response);
  }

  @Operation(summary = "Get NullPointerException",
          description = "Get NullPointerException",
          security = { @SecurityRequirement(name = "api-key") })
  @ApiResponses(value = {
          @ApiResponse(responseCode = "500", description = "NullPointerException handled",
                  content = @Content(schema = @Schema(oneOf = {String.class})))
  })
  @GetMapping(path = "/get/nullpointerexception")
  public ResponseEntity<SandboxResponseBody> sandboxGetNullPointerException(
  ) {
    exceptionHelper.throwNullpointer();
    return ResponseEntity.ok().build();
  }


  @Operation(summary = "Get Posts",
          description = "Get Post from jsonplaceholder",
          security = { @SecurityRequirement(name = "api-key") })
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Successful operation",
                  content = @Content(schema = @Schema(oneOf = {PostDTO.class})))
  })
  @GetMapping(path = "/get/jsonplaceholder/post")
  public ResponseEntity<List<PostDTO>> sandboxGetJsonplaceholderPost(
          @RequestParam List<Integer> postIds
  ) {
    List<PostDTO> result = Flux.merge(
            postIds.stream().map(postId -> jsonplaceholderConnector.getPost(postId))
                    .toList())
            .collectList()
            .block();
    return ResponseEntity.ok().body(result);
  }

  @Operation(summary = "Get Post",
          description = "Get Post from jsonplaceholder",
          security = { @SecurityRequirement(name = "api-key") })
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Successful operation",
                  content = @Content(schema = @Schema(oneOf = {PostDTO.class})))
  })
  @GetMapping(path = "/get/jsonplaceholder/post/{postId}")
  public ResponseEntity<PostDTO> sandboxGetJsonplaceholderPost(
          @PathVariable int postId
  ) {
    PostDTO result = jsonplaceholderConnector.getPost(postId).block();
    return ResponseEntity.ok().body(result);
  }

  @Operation(summary = "Get Comments",
          description = "Get Post Comments from jsonplaceholder",
          security = { @SecurityRequirement(name = "api-key") })
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Successful operation",
                  content = @Content(schema = @Schema(oneOf = {PostDTO.class})))
  })
  @GetMapping(path = "/get/jsonplaceholder/post/{postId}/comments")
  public ResponseEntity<List<CommentDTO>> sandboxGetJsonplaceholderComments(
          @PathVariable int postId
  ) {
    List<CommentDTO> result = jsonplaceholderConnector.getComments(postId).block();
    return ResponseEntity.ok().body(result);
  }

  @ExceptionHandler({NullPointerException.class})
  public ProblemDetail handleBillingServiceException(NullPointerException exception) {
    ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatusCode.valueOf(500));
    problemDetail.setTitle("This was a nullpointer exception");
    problemDetail.setDetail(exception.getMessage());
    return problemDetail;
  }

  @ExceptionHandler({WebClientResponseException.class})
  public ProblemDetail handleBillingServiceException(WebClientResponseException exception) {
    ProblemDetail problemDetail = ProblemDetail.forStatus(exception.getStatusCode());
    problemDetail.setTitle(exception.getStatusText());
    problemDetail.setDetail(exception.getMessage());
    return problemDetail;
  }

}
