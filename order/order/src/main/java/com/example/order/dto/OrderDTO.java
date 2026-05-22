package com.example.order.dto;

import java.time.LocalDateTime;

import com.example.order.entity.OrderStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderDTO {
	private Long productId;
	private Integer quantity;
	private LocalDateTime createdAt;
	@JsonIgnore
	private OrderStatus orderStatus;
}
