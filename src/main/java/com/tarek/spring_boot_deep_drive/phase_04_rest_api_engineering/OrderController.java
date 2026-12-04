package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering;

import com.tarek.spring_boot_deep_drive.entity.Order;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.dto.CreateOrder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
public class OrderController {


    @GetMapping
    public ResponseEntity<String> PlaceOrder(@RequestBody CreateOrder order)
    {

        return ResponseEntity.ok("Order created");

    }

}
