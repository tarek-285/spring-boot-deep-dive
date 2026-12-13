package com.tarek.spring_boot_deep_drive.phase_03_springboot_internal.event;

import com.tarek.spring_boot_deep_drive.email.EmailService;
import com.tarek.spring_boot_deep_drive.phase_03_springboot_internal.dto.OrderPlaceEvent;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.ast.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class OrderEmailListener {
    @Autowired
    private EmailService emailService;


    @EventListener
    public void handleOrderPlaced(OrderPlaceEvent orderPlaceEvent)
    {
        emailService.sendOrderConfirmation(orderPlaceEvent.userId(), orderPlaceEvent.orderId());
    }

}
