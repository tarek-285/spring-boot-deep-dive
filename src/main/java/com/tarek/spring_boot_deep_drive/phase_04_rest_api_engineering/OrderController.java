package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering;

import com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto.CreateOrder;
import com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto.OrderResponse;
import com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto.UpdateOrderRequest;
import com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto.UpdateQuantityRequest;
import com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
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


    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id)
    {
        return ResponseEntity.ok(orderService.getOrders(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> updateOrder(@PathVariable Long id,
                                                     @RequestBody UpdateOrderRequest updateOrderRequest)
    {
        OrderResponse orderResponse= orderService.updateOrder(id, updateOrderRequest);
        return ResponseEntity.ok(orderResponse);
    }

    //put mapping only for quantity
    @PatchMapping("/{id}/items/{itemId}")
    public ResponseEntity<OrderResponse> updateOrderItemQuantity(@PathVariable Long id,
                                                                 @PathVariable Long itemId,
                                                                 @RequestBody UpdateQuantityRequest updateQuantityRequest)
    {

      OrderResponse orderResponse=  orderService.updateOrderItemQuantity(id,itemId,updateQuantityRequest);
      return ResponseEntity.ok(orderResponse);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrders(@PathVariable Long id)
    {
        orderService.deleteOrdes(id);
        return ResponseEntity.noContent().build();
    }


}
