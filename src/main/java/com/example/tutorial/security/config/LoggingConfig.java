package com.example.tutorial.security.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Aspect
@Slf4j
public class LoggingConfig {

    @Before("com.example.tutorial.security.config.logService()")
    public void before(JoinPoint jp) {
        log.info("Method : {} == {}", jp.getSignature().getName(), jp.getSignature().getClass().getName());
    }

    @AfterReturning("com.example.tutorial.security.config.logService()")
    public void afterReturn(JoinPoint jp) {
        log.info("Method : {} == {}", jp.getSignature().getName(), jp.getSignature().getClass().getName());
    }

}
