package com.tarek.spring_boot_deep_drive.exception;

import com.tarek.spring_boot_deep_drive.customExpection.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static tools.jackson.databind.type.LogicalType.Map;

@RestControllerAdvice
@Slf4j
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


    @ExceptionHandler(DuplicateResourceFoundException.class)
    public ProblemDetail handleDuplicateResource(
            DuplicateResourceFoundException ex,
            HttpServletRequest request) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "DUPLICATE_RESOURCE",
                ex.getMessage(),
                request
        );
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
    @ExceptionHandler(EmailAlreadyFoundException.class)
    public ProblemDetail handleEmailException(EmailAlreadyFoundException ex ,HttpServletRequest  request)
    {
        return createProblem(
                HttpStatus.CONFLICT,
                "EMAIL_ALREADY_EXISTS",
                ex.getMessage(),
                request
        );
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex ,HttpServletRequest request)
    {
        ProblemDetail problemDetail =
                createProblem(HttpStatus.BAD_REQUEST,
                        "VALIDATION FAILED ",
                        "One or More fields are invalid",
                        request

                );
        Map<String ,String> fieldError= ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> Objects.requireNonNull(error.getDefaultMessage(), "Invalid value"),
                        (first ,second )-> first
                ));
        problemDetail.setProperty("fieldErrrors", fieldError);
        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex ,HttpServletRequest request)
    {

        log.error("Unexpected API error , ex");
        return createProblem(
              HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred",
                request
        );


    }



    private ProblemDetail createProblem(
            HttpStatus httpStatus,
            String errorCode,
            String details,
            HttpServletRequest request
    )
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(httpStatus , details);
        problemDetail.setTitle(httpStatus.getReasonPhrase());
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("errorCode" , errorCode);
        return problemDetail;
    }

}
