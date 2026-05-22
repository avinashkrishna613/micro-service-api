package com.example.api_gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "service.destinations")
public class APIGatewayDestinations {
	private String inventoryServiceUrl;
	private String orderServiceUrl;

	public String getInventoryServiceUrl() {
		return inventoryServiceUrl;
	}
	public void setInventoryServiceUrl(String inventoryServiceUrl) {
		this.inventoryServiceUrl = inventoryServiceUrl;
	}
	public String getOrderServiceUrl() {
		return orderServiceUrl;
	}
	public void setOrderServiceUrl(String orderServiceUrl) {
		this.orderServiceUrl = orderServiceUrl;
	}

}
