package com.tarek.spring_boot_deep_drive.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch= FetchType.LAZY)
    private Order order ;
    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;
    private Integer quantity ;
    private BigDecimal unitePrice;
    private BigDecimal subTotal;
    private Instant createdAt = Instant.now();

}
