package com.example.api_gateway;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({APIGatewayDestinations.class})
public class APIGatewayConfiguration {

	@Bean
	public RouteLocator routing(RouteLocatorBuilder builder, APIGatewayDestinations apiGatewayDestinations) {
		return builder.routes()
				.route("orders", r -> r.path("/api/v1/orders/", "/api/v1/orders/**")
						.uri(apiGatewayDestinations.getOrderServiceUrl()))
				.route("inventory", r -> r.path("/api/v1/product", "/api/v1/product/**")
						.uri(apiGatewayDestinations.getInventoryServiceUrl()))
				.build();
	}

}
