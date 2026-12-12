package com.tarek.spring_boot_deep_drive.customExpection;

public  abstract class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
