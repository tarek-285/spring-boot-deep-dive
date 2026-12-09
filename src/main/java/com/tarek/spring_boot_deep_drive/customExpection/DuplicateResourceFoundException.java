package com.tarek.spring_boot_deep_drive.customExpection;

public class DuplicateResourceFoundException extends RuntimeException{
  public DuplicateResourceFoundException(String message)

    {
        super(message);
    }
}
