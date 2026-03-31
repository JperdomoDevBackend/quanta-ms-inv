package com.quanta.ms.inv.infrastructurecross.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Order(-2)
public class GlobalExceptionHandler implements WebExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status;
        ApiResponseOut<Void> body;

        if (ex instanceof WebExchangeBindException bindEx) {
            status = HttpStatus.BAD_REQUEST;
            String errors = bindEx.getBindingResult().getFieldErrors().stream()
                    .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            body = new ApiResponseOut<>();
            body.setSuccess(false);
            body.setMessage("Validation failed: " + errors);
            logger.warn("Validation error: {}", errors);

        } else if (ex instanceof ApplicationException appEx) {
            status = appEx.getHttpStatus();
            body = new ApiResponseOut<>();
            body.setSuccess(false);
            body.setMessage(appEx.getMessage());
            logger.warn("Application error [{}]: {}", appEx.getCode(), appEx.getMessage());

        } else if (ex instanceof IllegalArgumentException illegalEx) {
            status = HttpStatus.BAD_REQUEST;
            body = new ApiResponseOut<>();
            body.setSuccess(false);
            body.setMessage(illegalEx.getMessage());
            logger.warn("Illegal argument: {}", illegalEx.getMessage());

        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            body = new ApiResponseOut<>();
            body.setSuccess(false);
            body.setMessage("Unexpected error");
            logger.error("Unexpected error", ex);
        }

        return writeResponse(exchange, status, body);
    }

    private Mono<Void> writeResponse(ServerWebExchange exchange, HttpStatus status, ApiResponseOut<?> body) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(body);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] fallback = "{\"status\":500,\"message\":\"Serialization error\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(fallback);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }
}
