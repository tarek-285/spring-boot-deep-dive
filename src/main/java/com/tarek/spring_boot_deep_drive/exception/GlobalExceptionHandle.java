package com.tarek.spring_boot_deep_drive.exception;

import com.tarek.spring_boot_deep_drive.customExpection.BadRequestException;
import com.tarek.spring_boot_deep_drive.customExpection.InsufficientStockException;
import com.tarek.spring_boot_deep_drive.customExpection.ResourceNotFountException;
import com.tarek.spring_boot_deep_drive.customExpection.ResponseException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static tools.jackson.databind.type.LogicalType.Map;

@RestControllerAdvice
public class GlobalExceptionHandle {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidArgument(IllegalArgumentException ex)
    {

        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseException> handleBadRequestException(BadRequestException exx,
                                                                       HttpServletRequest request)
    {
        ResponseException response= new ResponseException(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.name(),
                exx.getMessage(),
                request.getRequestURI(),
                null

        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ResponseException> handleInsufficientStock(InsufficientStockException ex,
                                                    HttpServletRequest request)
    {


        ResponseException rs= new ResponseException(
                Instant.now(),
                HttpStatus.CONFLICT.value(),
                "CONFLICT",
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(rs);

    }

    @ExceptionHandler(ResourceNotFountException.class)
    public ResponseEntity<ResponseException> handleInsufficientStock(ResourceNotFountException ex,
                                                                     HttpServletRequest request)
    {


        ResponseException rs= new ResponseException(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.name(),
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(rs);

    }
}
