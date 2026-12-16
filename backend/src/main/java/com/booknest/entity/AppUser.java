package com.booknest.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String name;
 @Column(nullable=false,unique=true,length=180) private String email;
 @Column(nullable=false) private String password;
 @Column(name="google_subject", unique=true, length=255) private String googleSubject;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Role role=Role.CUSTOMER;
 private LocalDateTime createdAt=LocalDateTime.now();
}
