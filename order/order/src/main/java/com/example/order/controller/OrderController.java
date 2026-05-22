package com.example.order.controller;

import java.net.URI;
import java.net.URISyntaxException;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.order.dto.OrderDTO;
import com.example.order.dto.PagedResponse;
import com.example.order.entity.Order;
import com.example.order.service.OrderService;

import lombok.NonNull;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
	private final OrderService orderService;

	OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping
	public ResponseEntity getOrders() {
		return ResponseEntity.ok().body(orderService.getAllOrders());
	}

	@PostMapping()
	public ResponseEntity createOrder(@NonNull @RequestBody OrderDTO orderDTO) throws URISyntaxException {
		Order order = orderService.createOrder(orderDTO);
		return ResponseEntity.created(new URI("/api/v1/orders/" + order.getId())).body("OK");
	}

	@PostMapping("/deploy")
	public Mono<String> deploy() {
		return Mono.just("Hello world");
		// Spring WebFlux itself subscribes to this Mono
		// when it needs to write the HTTP response
	}

	@PutMapping("/{orderId}")
	public ResponseEntity updateOrder(@NonNull @PathVariable Long orderId) {
		// Update order logic here
		orderService.updateOrder(orderId);
		return ResponseEntity.ok().body("Order updated successfully");
	}

	@GetMapping("/page")
	public ResponseEntity<PagedResponse<OrderDTO>> getOrders(
			@RequestParam(defaultValue = "0")  int page,
			@RequestParam(defaultValue = "20") int size) {
		size = Math.min(size, 100);
		Pageable pageable = PageRequest.of(page, size);
		return ResponseEntity.ok(orderService.getOrders(pageable));
	}
}
