package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering;

import com.tarek.spring_boot_deep_drive.customExpection.ResourceNotFountException;
import com.tarek.spring_boot_deep_drive.dto.CreateOrder;
import com.tarek.spring_boot_deep_drive.dto.OrderItemResponse;
import com.tarek.spring_boot_deep_drive.dto.OrderResponse;
import com.tarek.spring_boot_deep_drive.entity.Order;
import com.tarek.spring_boot_deep_drive.entity.Product;
import com.tarek.spring_boot_deep_drive.repository.OrderItemRepository;
import com.tarek.spring_boot_deep_drive.repository.OrderRepository;
import com.tarek.spring_boot_deep_drive.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService)
    {
        this.orderService= orderService;
    }



    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody CreateOrder order)
    {

        OrderResponse orderResponse= orderService.placeOrder(order);
        URI location = URI.create(
                "/api/order/"+orderResponse.orderId()
        );
       return ResponseEntity.created(location).body(orderResponse);

    }
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(Pageable pageable,
                                                            @RequestParam(required = false) List<Long>orderIds,
                                                            @RequestParam(required = false) List<Long> userIds,
                                                            @RequestParam(required = false) Integer minTotalProducts,
                                                            @RequestParam(required = false) Integer maxTotalProducts,
                                                            @RequestParam(required = false)BigDecimal minTotalPrice ,
                                                            @RequestParam(required = false) BigDecimal maxTotalPrice)

    {

      Page<OrderResponse> orderResponses=  orderService.getAllOrders(pageable, orderIds, userIds, minTotalProducts, maxTotalProducts, minTotalPrice, maxTotalPrice);

      return ResponseEntity.ok(orderResponses);
    }


    /*@GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id)
    {

    }
*/


}
