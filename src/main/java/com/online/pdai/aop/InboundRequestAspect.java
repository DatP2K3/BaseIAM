package com.online.pdai.aop;

import java.time.Duration;
import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.online.pdai.entity.RequestLog;
import com.online.pdai.model.ClientInfo;
import com.online.pdai.repository.RequestLogRepository;
import com.online.pdai.support.utils.ClientInfoUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class InboundRequestAspect {

    private final RequestLogRepository requestLogRepository;
    private final ObjectMapper objectMapper;

    @Around("within(@org.springframework.web.bind.annotation.RestController *) || "
            + "within(@org.springframework.stereotype.Controller *) || "
            + "@annotation(com.online.pdai.aop.InboundRequest) || "
            + "@within(com.online.pdai.aop.InboundRequest)")
    public Object captureInbound(ProceedingJoinPoint joinPoint) throws Throwable {
        Instant requestAt = Instant.now();
        HttpServletRequest request = currentRequest();
        HttpServletResponse response = currentResponse();
        InboundConfig config = resolveConfig(joinPoint);

        RequestLog.RequestLogBuilder logBuilder = RequestLog.builder();
        if (request != null) {
            ClientInfo clientInfo = ClientInfoUtils.extract(request);
            logBuilder
                    .method(request.getMethod())
                    .path(request.getRequestURI())
                    .queryString(request.getQueryString())
                    .clientIp(clientInfo.ip())
                    .clientDevice(clientInfo.device())
                    .clientBrowser(clientInfo.browser())
                    .clientOs(clientInfo.os())
                    .userAgent(clientInfo.userAgent());

            if (config.logRequestBody()) {
                logBuilder.requestBody(serializePayload(joinPoint.getArgs(), config.maxPayloadLength()));
            }
        }
        logBuilder.requestAt(requestAt);

        Object result;
        Integer status = null;
        String responseBody = null;

        try {
            result = joinPoint.proceed();
            if (config.logResponseBody()) {
                responseBody = serializePayload(result, config.maxPayloadLength());
            }

            status = resolveStatus(result);
            return result;
        } catch (Throwable ex) {
            responseBody = config.logResponseBody() ? safeMessage(ex) : null;
            status = 500;
            throw ex;
        } finally {
            Instant responseAt = Instant.now();
            if (status == null) {
                if (response != null) {
                    status = response.getStatus();
                } else {
                    status = 200;
                }
            }
            RequestLog requestLog = logBuilder
                    .status(status)
                    .responseBody(responseBody)
                    .responseAt(responseAt)
                    .durationMs(Duration.between(requestAt, responseAt).toMillis())
                    .build();
            requestLogRepository.save(requestLog);
        }
    }

    private InboundConfig resolveConfig(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        InboundRequest methodAnnotation = AnnotationUtils.findAnnotation(signature.getMethod(), InboundRequest.class);
        InboundRequest typeAnnotation =
                AnnotationUtils.findAnnotation(signature.getDeclaringType(), InboundRequest.class);
        InboundRequest annotation = methodAnnotation != null ? methodAnnotation : typeAnnotation;
        if (annotation == null) {
            return InboundConfig.defaults();
        }
        return new InboundConfig(
                annotation.logRequestBody(), annotation.logResponseBody(), annotation.maxPayloadLength());
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private HttpServletResponse currentResponse() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getResponse() : null;
    }

    private Integer resolveStatus(Object result) {
        if (result instanceof ResponseEntity<?> responseEntity) {
            return responseEntity.getStatusCode().value();
        }
        return null;
    }

    private String serializePayload(Object payload, int maxLength) {
        if (payload == null) {
            return null;
        }

        try {
            String raw = objectMapper.writeValueAsString(payload);
            if (maxLength > 0 && raw.length() > maxLength) {
                return raw.substring(0, maxLength);
            }
            return raw;
        } catch (JsonProcessingException ex) {
            String fallback = payload.toString();
            if (maxLength > 0 && fallback.length() > maxLength) {
                return fallback.substring(0, maxLength);
            }
            return fallback;
        }
    }

    private String safeMessage(Throwable ex) {
        String message = ex.getMessage();
        if (!StringUtils.hasText(message)) {
            return ex.getClass().getSimpleName();
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    private record InboundConfig(boolean logRequestBody, boolean logResponseBody, int maxPayloadLength) {
        private static InboundConfig defaults() {
            return new InboundConfig(true, true, 2000);
        }
    }
}
