package com.tarek.spring_boot_deep_drive.customExpection;

public class EmailAlreadyFoundException extends BusinessException{
    public EmailAlreadyFoundException(String message) {
        super(message);
    }
}
