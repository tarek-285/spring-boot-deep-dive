package com.tarek.spring_boot_deep_drive.email;

public interface EmailService {

    void sendOrderConfirmation(Long userId, Long orderId);

}
