package com.example.order.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.order.config.ApiClient;
import com.example.order.dto.OrderDTO;
import com.example.order.dto.PagedResponse;
import com.example.order.entity.Order;
import com.example.order.entity.OrderStatus;
import com.example.order.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final ApiClient apiClient;
	private final PaymentService paymentService;

	OrderService(OrderRepository orderRepository, ApiClient apiClient, PaymentService paymentService) {
		this.paymentService = paymentService;
		this.orderRepository = orderRepository;
		this.apiClient = apiClient;
	}

	public List<Order> getAllOrders() {
		return orderRepository.findAll();
	}

	@Transactional
	public Order createOrder(OrderDTO orderDTO) {
		Long productId = orderDTO.getProductId();
		Integer quantity = orderDTO.getQuantity();

		Order order = new Order();
		order.setQuantity(quantity);
		order.setProductId(productId);
		ResponseEntity<String> responseEntity = apiClient.reduceProductQuantity(productId, quantity);
		if (responseEntity != null && HttpStatus.CONFLICT.equals(responseEntity.getStatusCode())) {
			order.setStatus(OrderStatus.FAILED);
		} else {
			order.setStatus(OrderStatus.CONFIRMED);
		}
		orderRepository.save(order);
		try {
			paymentService.makePayment();
		} catch (RuntimeException e) {
			System.out.println("Payment failed");
		}
		return order;
	}

	public void updateOrder(Long orderId) {
		orderRepository.updateOrderStatus(orderId);
	}

	public PagedResponse<OrderDTO> getOrders(Pageable pageable) {
		Page<Order> orderPage = orderRepository.findAll(pageable);
		// Map entity → DTO
		Page<OrderDTO> dtoPage = orderPage.map(order -> new OrderDTO(
				order.getId(),
				order.getQuantity(),
				order.getCreatedAt(),
				order.getStatus()
		));
		return PagedResponse.from(dtoPage);
	}
}
