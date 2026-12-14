package com.yash.ProductManagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.yash.ProductManagement.enums.OrderStatus;

import lombok.Data;

@Data
public class OrderResponse {
	private Long orderId;
	private Long userId;
	private String customerEmail;
	private String shippingAddressSummary;
	private BigDecimal totalAmount;
	private OrderStatus status;
	private LocalDateTime orderDate;
	private List<OrderItemResponse> items;
}
