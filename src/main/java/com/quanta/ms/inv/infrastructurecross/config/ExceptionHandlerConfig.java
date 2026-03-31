package com.quanta.ms.inv.infrastructurecross.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quanta.ms.inv.infrastructurecross.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExceptionHandlerConfig {

    @Bean
    public GlobalExceptionHandler globalExceptionHandler(ObjectMapper objectMapper) {
        return new GlobalExceptionHandler(objectMapper);
    }
}
