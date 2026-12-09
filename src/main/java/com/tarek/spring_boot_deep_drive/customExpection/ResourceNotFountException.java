package com.tarek.spring_boot_deep_drive.customExpection;

public class ResourceNotFountException extends RuntimeException{

   public   ResourceNotFountException (String message)
    {
        super(message);;
    }
}
