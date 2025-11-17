package com.betting.settlement.exception;

import com.betting.settlement.response.ApiResponse;
import com.betting.settlement.response.ResponseFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private final ResponseFactory responseFactory;

    public GlobalExceptionHandler(ResponseFactory responseFactory) {
        this.responseFactory = responseFactory;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.toList());

        ApiResponse<Object> response = responseFactory.error("Validation failed", HttpStatus.BAD_REQUEST);
        response.setData(errors);
        log.error(ex.getMessage(), ex.getStackTrace());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(EntityNotFoundException ex) {
        ApiResponse<Object> response =
                responseFactory.error(ex.getMessage(), HttpStatus.NOT_FOUND);
        log.error(ex.getMessage(), ex.getStackTrace());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(DuplicateBetException.class)
    public ResponseEntity<ApiResponse<Object>> handleDuplicateBet(DuplicateBetException ex) {
        log.error(ex.getMessage(), ex.getStackTrace());

        ApiResponse<Object> response =
                responseFactory.error(ex.getMessage(), HttpStatus.CONFLICT);

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleAll(Exception ex) {
        ApiResponse<Object> response =
                responseFactory.error(Optional.ofNullable(ex.getMessage()).orElse("Internal Server Error"),
                        HttpStatus.INTERNAL_SERVER_ERROR);
        log.error(ex.getMessage(), ex.getStackTrace());
        return ResponseEntity.internalServerError().body(response);
    }
}
