package com.example.bank.security.config;

import org.aspectj.lang.annotation.Pointcut;

public class LoggerFilePath {

    @Pointcut("execution(* com.example.bank.service.*.*(...))")
    public void logService() {
    }

    @Pointcut("execution(* com.example.bank.controller.*.*(...))")
    public void logController() {
    }
}
