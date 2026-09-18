package com.example.tutorial.security.config;

import org.aspectj.lang.annotation.Pointcut;

public class LoggerFilePath {

    @Pointcut("execution(* com.example.tutorial.service.*.*(...))")
    public void logService() {
    }

    @Pointcut("execution(* com.example.tutorial.controller.*.*(...))")
    public void logController() {
    }
}
