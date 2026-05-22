package com.example.inventory.controller;

import java.net.URI;
import java.net.URISyntaxException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.inventory.dto.ProductDTO;
import com.example.inventory.entity.Product;
import com.example.inventory.exceptions.ProductNotFoundException;
import com.example.inventory.exceptions.ProductOutOfQuantityException;
import com.example.inventory.service.ProductService;

import lombok.NonNull;

@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

	private final ProductService productService;

	ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping("/{productId}")
	public ResponseEntity getProduct(@NonNull @PathVariable Long productId) {
		if (productId < 0) {
			return ResponseEntity.badRequest().body("Invalid ProductId sent");
		}
		Product product = productService.getProduct(productId);
		if (product == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok().body(product);
	}

	@PutMapping("/{productId}/reduce/{quantity}")
	public ResponseEntity reduceQuantity(@NonNull @PathVariable Long productId, @NonNull @PathVariable Integer quantity) {
		if (productId < 0) {
			return ResponseEntity.badRequest().body("Invalid ProductId sent");
		}
		productService.reduceQuantity(productId, quantity);
		return ResponseEntity.ok("OK");
	}

	@PostMapping()
	public ResponseEntity addProduct(@NonNull @RequestBody ProductDTO productDTO) throws URISyntaxException {
		Product product = productService.saveProduct(productDTO);
		return ResponseEntity.created(new URI("/api/v1/product/" + product.getId())).body("OK");
	}

	@ExceptionHandler(ProductNotFoundException.class)
	public ResponseEntity handleProductNotFoundException(Exception exception) {
		return ResponseEntity.notFound().build();
	}

	@ExceptionHandler(ProductOutOfQuantityException.class)
	public ResponseEntity handleProductNotFoundException(ProductOutOfQuantityException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body("out of stock");
	}
}
