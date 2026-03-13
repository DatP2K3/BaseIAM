package com.online.pdai.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface InboundRequest {
    boolean logRequestBody() default true;

    boolean logResponseBody() default true;

    int maxPayloadLength() default 2000;
}
