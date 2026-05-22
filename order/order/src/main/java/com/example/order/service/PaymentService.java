package com.example.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void makePayment() {
		System.out.println("Payment successful");
		throw new RuntimeException("Payment failed");
	}

}
