package com.example.inventory.exceptions;

public class ProductOutOfQuantityException extends RuntimeException {
	public ProductOutOfQuantityException(String message) {
		super(message);
	}
}
