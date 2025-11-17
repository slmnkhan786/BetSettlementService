package com.betting.settlement.response;

import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private Instant timestamp;
    private int status;
    private String message;
    private T data;
}
