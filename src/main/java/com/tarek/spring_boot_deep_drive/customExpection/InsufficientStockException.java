package com.tarek.spring_boot_deep_drive.customExpection;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message)
    {
        super(message);
    }

}
