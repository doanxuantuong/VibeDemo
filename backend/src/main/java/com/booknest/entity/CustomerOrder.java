package com.booknest.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
@Entity @Table(name="orders") @Getter @Setter @NoArgsConstructor
public class CustomerOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=30) private String orderCode;
 @ManyToOne(optional=false) private AppUser user;
 @Column(nullable=false) private String recipientName;
 @Column(nullable=false) private String phone;
 @Column(nullable=false,length=500) private String address;
 @Column(length=180) private String email;
 @Column(nullable=false,length=20) private String paymentMethod="COD";
 @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status=OrderStatus.PENDING;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal shippingFee;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
 private LocalDateTime createdAt=LocalDateTime.now();
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<OrderItem> items=new ArrayList<>();
}
