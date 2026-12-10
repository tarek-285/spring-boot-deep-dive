package com.tarek.spring_boot_deep_drive.customExpection;

public class BadRequestException extends RuntimeException{
    public BadRequestException(String message)
    {
        super(message);
    }
}
