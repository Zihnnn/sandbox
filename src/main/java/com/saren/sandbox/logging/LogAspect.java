package com.saren.sandbox.logging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saren.sandbox.logging.annotation.LogIgnore;
import com.saren.sandbox.logging.annotation.LogIgnoreParam;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final ObjectMapper objectMapper;

    @Around("com.saren.sandbox.logging.LogServicePointcut.allSpringRestMappings()")
    public Object logsREST(final ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        boolean ignoreMethod = false;
        for (Annotation annotation : signature.getMethod().getAnnotations()) {
            if (annotation instanceof LogIgnore) {
                ignoreMethod = true;
            }
        }

        // time that request processing begins
        final long methodStartTime = System.currentTimeMillis();

        // get request from context
        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        // get response from context
        HttpServletResponse response =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getResponse();

        Object responseBody = null;
        Throwable throwable = null;
        try {
            // get body returned by rest service
            responseBody =  pjp.proceed();
            return responseBody;
        } catch (Throwable t) {
            // if an error happens, set throwable
            throwable = t;
            throw t;
        } finally {
            if (!ignoreMethod) {
                if (responseBody instanceof CompletableFuture) {
                    try {
                        responseBody = ((CompletableFuture<?>) responseBody).get();
                    } catch (Exception e) {
                        throwable = e;
                    }
                }
                // log
                String enterTimeStamp = new Timestamp(methodStartTime).toString();
                String processingTime = (Long.toString(System.currentTimeMillis() - methodStartTime));
                String requestHttpMethod = request.getMethod();
                String requestURI = request.getRequestURI();
                String requestParams = getRequestParamStringFromRequest(request);
                String requestPayload = getPayloadStringFromRequest(request);
                String responsePayload = formatToJson(responseBody);
                String rootCause = throwable != null ? getRootCause(throwable) : "";
                System.out.println(
                        String.format("enterTimeStamp: %s, processingTime: %s, requestHttpMethod: %s, requestURI: %s, requestParams: %s, requestPayload: %s, responsePayload: %s",
                                enterTimeStamp,
                                processingTime,
                                requestHttpMethod,
                                requestURI,
                                requestParams,
                                requestPayload,
                                responsePayload));
            }
        }
    }

    private String getRootCause(Throwable t) {
        return Arrays.stream(t.getStackTrace())
                .filter(stackTraceElement -> stackTraceElement.getClassName().startsWith("com.saren"))
                .map(StackTraceElement::toString)
                .findFirst().orElse("");
    }

    private String getRequestParamStringFromRequest(HttpServletRequest request) throws JsonProcessingException {
        return request.getParameterMap().entrySet().stream()
                .map(requestParam -> {
                    try {
                        return objectMapper.writeValueAsString(requestParam);
                    } catch (JsonProcessingException ex) {
                        return "";
                    }
                })
                .collect(Collectors.joining(""));
    }

    private String getPayloadStringFromRequest(HttpServletRequest request)
            throws IOException {
        // if request contains payload
        if (request.getContentLength() > 0) {
            // if contentType is not a multipart file, log the body, else log the size of the file
            if (request.getContentType() == null || !request.getContentType().contains("multipart")) {
                // get payload string from BufferedReader of request
                // this requires ContentCachingFilter since request.getReader() only can be called once, and it's already been called by spring to deserialize the request body
                return request.getReader().lines().map(s -> s.trim())
                        .collect(Collectors.joining(""));
            } else {
                return "file of size: " + request.getContentLength();
            }
        }
        return "";
    }

    @Around("com.saren.sandbox.logging.LogServicePointcut.annotationLogMethod()")
    public Object logMethod(ProceedingJoinPoint pjp) throws Throwable {
        // time that request processing begins
        final long methodStartTime = System.currentTimeMillis();

        Object methodReturnValue = null;
        Throwable throwable = null;

        try {
            methodReturnValue = pjp.proceed();
            return methodReturnValue;
        } catch (Throwable t) {
            throwable = t;
            throw t;
        } finally {
            if (methodReturnValue instanceof CompletableFuture) {
                try {
                    methodReturnValue = ((CompletableFuture<?>) methodReturnValue).get();
                } catch (Exception e) {
                    throwable = e;
                }
            }
            // log
            String enterTimeStamp = new Timestamp(methodStartTime).toString();
            String processingTime = (Long.toString(System.currentTimeMillis() - methodStartTime));
            String methodName = (pjp.getSignature().getDeclaringTypeName() + "." + pjp.getSignature().getName());
            String methodParameters = getMethodParameters(pjp);
            String methodResponseAsJson = formatToJson(methodReturnValue);
            String rootCause = throwable != null ? getRootCause(throwable) : "";
            System.out.println(String.format("enterTimeStamp: %s, processingTime: %s, methodName: %s, methodParameters: %s, methodResponseAsJson: %s",
                    enterTimeStamp,
                    processingTime,
                    methodName,
                    methodParameters,
                    methodResponseAsJson));
        }
    }

    private String getMethodParameters(ProceedingJoinPoint pjp) {
        //get all annotations for arguments
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        final Annotation[][] annotations = signature.getMethod().getParameterAnnotations();
        List<String> parameters = new ArrayList<>();
        for (int i = 0; i < pjp.getArgs().length; i++) {
            boolean includeParam = true;
            for (Annotation annotation : annotations[i]) {
                if (annotation instanceof LogIgnoreParam) {
                    includeParam = false;
                }
            }
            final Object arg = pjp.getArgs()[i];
            String parameterValue;
            if (!includeParam) {
                parameterValue = "IGNORED";
            } else if (arg != null && arg.getClass() == byte[].class) {
                parameterValue = "byte[]";
            } else if (arg == null) {
                parameterValue = "null";
            } else {
                parameterValue = arg.toString();
            }
            parameters.add(signature.getParameterNames()[i] + ":" + parameterValue);
        }

        return StringUtils.collectionToDelimitedString(parameters, " - ");
    }

    private String formatToJson(Object body) {
        // if body exists
        if (body != null) {
            String bodyString = "";
            // if body is not already string format
            if (!(body instanceof String)) {
                try {
                    // convert body to JSON string using objectMapper
                    bodyString = objectMapper
                            .writeValueAsString(body);
                } catch (JsonProcessingException e) {
                    // Catch and swallow - return result as parsing error
                    return "JSON parsing error";
                }
            } else {
                bodyString = (String)body;
            }
            return bodyString;
        }
        return "";
    }
}
