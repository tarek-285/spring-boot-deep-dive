package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering;

import com.tarek.spring_boot_deep_drive.customExpection.DuplicateResourceFoundException;
import com.tarek.spring_boot_deep_drive.customExpection.InsufficientStockException;
import com.tarek.spring_boot_deep_drive.customExpection.ResourceNotFountException;
import com.tarek.spring_boot_deep_drive.dto.*;
import com.tarek.spring_boot_deep_drive.entity.*;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation.PageableValidator;
import com.tarek.spring_boot_deep_drive.repository.OrderItemRepository;
import com.tarek.spring_boot_deep_drive.repository.OrderRepository;
import com.tarek.spring_boot_deep_drive.repository.ProductRepository;
import com.tarek.spring_boot_deep_drive.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private static final Set<String> ALLOWED_SORT_FIELD= Set.of("totalProduct","totalPrice");
    public OrderService(ProductRepository productRepository,
                        OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        UserRepository userRepository)
    {
        this.orderRepository = orderRepository;
        this.productRepository= productRepository;
        this.orderItemRepository= orderItemRepository;
        this.userRepository=userRepository;
    }


    @Transactional
    public OrderResponse placeOrder(CreateOrder createOrder)
    {
      User user =  userRepository.findById(createOrder.userId()).orElseThrow(
                ()->new ResourceNotFountException("User not Found with id: "+createOrder.userId()));

      //Reject duplicate product item reqeust
        Map<Long ,Integer> requestedItems= new LinkedHashMap<>();

        for(OrderItemRequest orderItemRequest: createOrder.oderItems())
        {
            if(requestedItems.putIfAbsent(orderItemRequest.productId(), orderItemRequest.quantity())!=null)
            {
                throw new DuplicateResourceFoundException("Duplicate product id: " +orderItemRequest.productId());
            }
        }


        List<Product> products =productRepository.findAllProductForUpdate(requestedItems.keySet());

        //check all product exist and map id to product

        Map<Long, Product> productMap= products.stream().collect(
                Collectors.toMap(Product::getId,
                        Function.identity())
        );

        if(productMap.size()!= requestedItems.size())
        {
            throw new ResourceNotFountException("Some products are  missing ");
        }

        //create order

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PROCESSING);

        //process each requested product
        List<OrderItem> orderItems =new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        Integer totalProduct =0;
        for(Map.Entry<Long ,Integer> entry: requestedItems.entrySet())
        {
           Product product= productMap.get(entry.getKey());
           Integer quantity = entry.getValue();

           //stock availability
            if(product.getStock()<quantity)
            {
                throw new InsufficientStockException("Insufficient stock for "+product.getName());
            }

            BigDecimal subTotal =product.getPrice().multiply(BigDecimal.valueOf(quantity));
          totalPrice=  totalPrice.add(subTotal);
          totalProduct+=quantity;

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitePrice(product.getPrice());
            orderItem.setSubTotal(subTotal);
            orderItems.add(orderItem);

            product.setStock(product.getStock()-quantity);

        }


        order.setTotalProduct(totalProduct);
        order.setOrderItems(orderItems);
        order.setTotalPrice(totalPrice);
        orderRepository.save(order);



     return mapToResponse(order);

    }

    @Transactional
    public Page<OrderResponse> getAllOrders(Pageable pageable, List<Long> orderId, List<Long> userIds, Integer minTotalProduct,
                                            Integer maxTotalProduct, BigDecimal minTotalPrice ,BigDecimal maxTotalPrice)
    {

        PageableValidator.pageValidator(pageable,ALLOWED_SORT_FIELD);
        Specification<Order> orderSpecification =OrderCriteriaBuilder.build(orderId, userIds, minTotalProduct,
                                                 maxTotalProduct, minTotalPrice, maxTotalPrice);
       Page<Order>   orders= orderRepository.findAll(orderSpecification, pageable);

      Page<OrderResponse> mapOrder= orders.map(this::mapToResponse);
      return mapOrder;
    }



    public OrderResponse mapToResponse(Order order)
    {
        List<OrderItemResponse> orderItemResponses =
                order.getOrderItems().stream().map( item->
                        new OrderItemResponse(
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getUnitePrice(),
                                item.getSubTotal()
                        )).toList();




        return new OrderResponse(
                order.getUser().getId(),
                order.getId(),
                order.getStatus().name(),
                order.getTotalProduct(),
                order.getTotalPrice(),
                orderItemResponses,
                order.getOrderDate()

        );
    }

}
