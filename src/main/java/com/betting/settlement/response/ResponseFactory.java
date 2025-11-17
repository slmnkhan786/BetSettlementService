package com.betting.settlement.response;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ResponseFactory {

    public <T> ApiResponse<T> success(String message, T data, HttpStatus status) {
        return ApiResponse.<T>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .message(message)
                .data(data)
                .build();
    }

    public ApiResponse<Object> error(String message, HttpStatus status) {
        return ApiResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .message(message)
                .data(null)
                .build();
    }
}
