package com.example.order.config;

import org.springframework.http.ResponseEntity;

public interface ApiClient {
	ResponseEntity<String> reduceProductQuantity(Long productId, Integer quantity);
}
