package com.tarek.spring_boot_deep_drive.customExpection;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

public record ResponseException(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String ,Object> details
) {

}
