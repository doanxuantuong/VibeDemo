package com.booknest.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="books") @Getter @Setter @NoArgsConstructor
public class Book {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=220) private String title;
 @Column(nullable=false,length=180) private String author;
 @Column(nullable=false,length=100) private String category;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
 @Column(precision=12,scale=2) private BigDecimal oldPrice;
 @Column(length=1000) private String description;
 @Column(length=1000) private String cover;
 private Double rating=0.0;
 private Integer reviews=0;
 private Integer stock=20;
 private Boolean active=true;
}
