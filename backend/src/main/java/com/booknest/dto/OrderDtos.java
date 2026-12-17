package com.booknest.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public class OrderDtos {
 public record ItemRequest(@NotNull Long bookId,@Min(1) @Max(50) int quantity) {}
 public record CreateOrderRequest(@NotEmpty List<ItemRequest> items,@NotBlank String recipientName,@NotBlank String phone,@NotBlank String address,@Email String email,String paymentMethod,String coupon) {}
 public record StatusRequest(@NotNull com.booknest.entity.OrderStatus status) {}
}
