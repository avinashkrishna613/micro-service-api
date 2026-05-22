package com.example.inventory.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.inventory.dto.ProductDTO;
import com.example.inventory.entity.Product;
import com.example.inventory.exceptions.ProductNotFoundException;
import com.example.inventory.exceptions.ProductOutOfQuantityException;
import com.example.inventory.repository.ProductRepository;

import lombok.NonNull;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public Product getProduct(Long productId) {
		return productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product Not Found"));
	}

	public void reduceQuantity(@NonNull Long productId, int quantity) {
		Product product = getProduct(productId);
		Integer availableQuantity = product.getQuantity();
		if (availableQuantity < quantity) {
			throw new ProductOutOfQuantityException("Product has less quantity");
		}
		product.setQuantity(availableQuantity-quantity);
		productRepository.saveAndFlush(product);
	}

	public Product saveProduct(ProductDTO productDTO) {
		Product product = new Product();
		product.setName(productDTO.getName());
		product.setQuantity(productDTO.getQuantity());
		return productRepository.save(product);
	}
}
