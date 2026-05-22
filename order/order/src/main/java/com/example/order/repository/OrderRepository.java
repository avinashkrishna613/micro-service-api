package com.example.order.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.order.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	@Modifying
	@Transactional
	@Query("UPDATE Order o SET o.status = 'CONFIRMED' WHERE o.id = :orderId")
	Integer updateOrderStatus(@Param("orderId") Long orderId);

	Page<Order> findAll(Pageable pageable);
}
