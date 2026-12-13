package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.service;

import com.tarek.spring_boot_deep_drive.customExpection.*;
import com.tarek.spring_boot_deep_drive.entity.*;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation.PageableValidator;
import com.tarek.spring_boot_deep_drive.phase_03_springboot_internal.dto.OrderPlaceEvent;
import com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto.*;
import com.tarek.spring_boot_deep_drive.repository.OrderItemRepository;
import com.tarek.spring_boot_deep_drive.repository.OrderRepository;
import com.tarek.spring_boot_deep_drive.repository.ProductRepository;
import com.tarek.spring_boot_deep_drive.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher eventPublisher;
    private static final Set<String> ALLOWED_SORT_FIELD= Set.of("totalProduct","totalPrice");
    public OrderService(ProductRepository productRepository,
                        OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        UserRepository userRepository,
                        ApplicationEventPublisher publisher)
    {
        this.orderRepository = orderRepository;
        this.productRepository= productRepository;
        this.orderItemRepository= orderItemRepository;
        this.userRepository=userRepository;
        this.eventPublisher = publisher;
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
      Order myOrder= orderRepository.save(order);
        eventPublisher.publishEvent(
                new OrderPlaceEvent(
                        myOrder.getId(),
                        myOrder.getUser().getId(),
                        myOrder.getTotalPrice()
                )
        );



     return mapToResponse(order);

    }

    @Transactional
    public Page<OrderResponse> getAllOrders(Pageable pageable, List<Long> orderId, List<Long> userIds, Integer minTotalProduct,
                                            Integer maxTotalProduct, BigDecimal minTotalPrice ,BigDecimal maxTotalPrice)
    {

        PageableValidator.pageValidator(pageable,ALLOWED_SORT_FIELD);
        Specification<Order> orderSpecification = OrderCriteriaBuilder.build(orderId, userIds, minTotalProduct,
                                                 maxTotalProduct, minTotalPrice, maxTotalPrice);
       Page<Order>   orders= orderRepository.findAll(orderSpecification, pageable);

      Page<OrderResponse> mapOrder= orders.map(this::mapToResponse);
      return mapOrder;
    }


    //Put replace
  @Transactional
    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest orderRequest)
    {


        if(orderRequest.itemRequests()==null)
        {
            throw new BadRequestException("At least one item mandatory for for update the order: "+ orderId);
        }

        User user= userRepository.findById(orderRequest.userId())
                .orElseThrow(()-> new ResourceNotFountException("User not fount with id"+orderRequest.userId()));



        //Order existence
        Order order = orderRepository.findById(orderId).orElseThrow(
                ()-> new ResourceNotFountException("Order not found with orderId: "+orderId)
        );


        //Duplicate product id validation

        Map<Long ,Integer> requestedItems = new LinkedHashMap<>();



        for(OrderItemRequest orderItemRequest: orderRequest.itemRequests())
        {

            if(requestedItems.putIfAbsent(orderItemRequest.productId(), orderItemRequest.quantity()) != null)
            {
                throw  new BadRequestException("Requested product found more than 1 times: "+orderItemRequest.productId());
            }

        }




        //Collect all product from db : new product + old product

        Set<Long> productIds = new HashSet<>(requestedItems.keySet());

        order.getOrderItems().forEach(item-> productIds.add(item.getProduct().getId()));

        System.out.println("Is product query executed????/");

        List<Product> products= productRepository.findAllProductForUpdate(productIds);


        //Map for product id and product

       Map<Long, Product> productMap= products.stream().collect(Collectors.toMap(Product::getId , Function.identity()));

        //Product availability
         if(productMap.size()!= productIds.size())
         {
             throw new ResourceNotFountException("Some products are not available");
         }


        //Replace old stock in product
        for(OrderItem orderItem: order.getOrderItems())
        {
          Product oldProduct=  productMap.get(orderItem.getProduct().getId());
          oldProduct.setStock(oldProduct.getStock()+orderItem.getQuantity());
        }


        //Set Total price total product zero clear old orderItem
        order.getOrderItems().clear();
        order.setTotalProduct(0);
        order.setTotalPrice(BigDecimal.ZERO);


        //Process new orderItem request
        List<OrderItem> orderItems= new ArrayList<>();
        //orderItem create, check stock quantity , update product stock ,set subtotal , set product , setOrder ,update totalProduct , totalPrice ,

         Integer totalProduct= 0;
         BigDecimal totalPrice=BigDecimal.ZERO;
        for(Map.Entry<Long,Integer>orderItementry: requestedItems.entrySet())
        {
            OrderItem orderItem= new OrderItem();
            orderItem.setOrder(order);
            Product product = productMap.get(orderItementry.getKey());
            if(orderItementry.getValue()>product.getStock())
            {
                throw new InsufficientStockException("Insufficient stock  for product: "+product.getName());
            }
            product.setStock(product.getStock()-orderItementry.getValue());

            BigDecimal subtotalPrice= product.getPrice().multiply(BigDecimal.valueOf(orderItementry.getValue()));
            totalProduct+=orderItementry.getValue();
            totalPrice= totalPrice.add(subtotalPrice);

            orderItem.setQuantity(orderItementry.getValue());
            orderItem.setProduct(product);
            orderItem.setSubTotal(subtotalPrice);
            orderItem.setUnitePrice(product.getPrice());
            orderItems.add(orderItem);
        }


        //Update the Order;
        //save order
        //return response
        for(OrderItem orderIte: orderItems)
        {
            order.getOrderItems().add(orderIte);
        }
        order.setTotalProduct(totalProduct);
        order.setTotalPrice(totalPrice);

        return mapToResponse(order);



    }



    //Patch update order item quantity
    @Transactional
    public OrderResponse updateOrderItemQuantity(Long orderId, Long itemId ,UpdateQuantityRequest updateQuantityRequest)
    {
      User user =userRepository.findById(updateQuantityRequest.userId())
              .orElseThrow(()-> new ResourceNotFountException("User not found with id: "+updateQuantityRequest.userId()));
      Order order = orderRepository.findById(orderId)
              .orElseThrow(()-> new ResourceNotFountException("Order not found with id: "+ orderId));

      OrderItem orderItem = order.getOrderItems().stream().
              filter(orderItems-> orderItems.getId().equals(itemId))
              .findFirst()
              .orElseThrow(()-> new ResourceNotFountException("Order item  id not found with id "+itemId));



        Product product= productRepository.findByIdForUpdate(orderItem.getProduct().getId())
                        .orElseThrow(()->  new ResourceNotFountException("Product not found with id id: " + orderItem.getProduct().getId()));

        Integer oldQuantity = orderItem.getQuantity();
        Integer difference = updateQuantityRequest.quantity()-oldQuantity;

        if(difference>product.getStock())
        {
            throw new InsufficientStockException("Insufficient stock for product "+ product.getId());
        }

        //set the request quantity
        orderItem.setQuantity(updateQuantityRequest.quantity());
        //update the product stock
        product.setStock(product.getStock()- difference) ;

        recalculateOrder(order,orderItem , difference);

        return mapToResponse(order);







    }




    public void deleteOrdes(Long id)
    {
      Order order=  orderRepository.findById(id).orElseThrow(()-> new ResourceNotFountException("Order not found with id: "+id));
      orderRepository.delete(order);
    }


    private void recalculateOrder(Order order,OrderItem orderItem, Integer dif) {

      // OrderItem orderItem= order.getOrderItems().get(itemId.intValue());
       BigDecimal newSubTotal= orderItem.getUnitePrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

       order.setTotalPrice(order.getTotalPrice().add(newSubTotal).subtract(orderItem.getSubTotal()));

       orderItem.setSubTotal(newSubTotal);
       order.setTotalProduct(order.getTotalProduct()+dif);

    }

    public OrderResponse mapToResponse(Order order)
    {
        List<OrderItemResponse> orderItemResponses =
                order.getOrderItems().stream().map( item->
                        new OrderItemResponse(
                                item.getId(),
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

    public OrderResponse getOrders(Long id) {


        Order order= orderRepository.findById(id).orElseThrow(()-> new ResourceNotFountException("Order not found with id: "+id));
        return mapToResponse(order);
    }
}
