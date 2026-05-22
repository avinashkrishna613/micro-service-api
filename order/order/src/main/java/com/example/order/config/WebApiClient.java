package com.example.order.config;

import java.time.Duration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Component("apiClient")
@ConditionalOnProperty(name = "client.type", havingValue = "webclient")
@Profile("dev")
public class WebApiClient implements ApiClient {

	private final WebClient webClient = WebClient.builder().baseUrl("http://localhost:8081/api/v1/product").build();;
	// Retry parameters - read from configuration instead if you prefer
	private static final int MAX_ATTEMPTS = 4;           // total attempts (initial + retries)
	private static final Duration MIN_BACKOFF = Duration.ofMillis(500);
	private static final Duration MAX_BACKOFF = Duration.ofSeconds(5);
	private static final double JITTER_FACTOR = 0.5;     // 0.0 => no jitter, up to 1.0 recommended

	@Override
	public ResponseEntity<String> reduceProductQuantity(Long productId, Integer quantity) {
		try {
			webClient
					.put()
					.uri("/" + productId + "/reduce/" + quantity)
					.retrieve()
					.onStatus(
							httpStatusCode -> httpStatusCode.is4xxClientError() || httpStatusCode.is5xxServerError(),
							clientResponse -> clientResponse
								.bodyToMono(String.class)        // read error body from response
								.flatMap(errorBody -> {
									System.out.println(Thread.currentThread().getName() + " Error vachindi puka");
									return clientResponse.createException().flatMap(Mono::error);
								})
						)
					.bodyToMono(String.class)
					// Retry logic with backoff + jitter. Only retry for certain exception types / statuses.
					.retryWhen(Retry.backoff(MAX_ATTEMPTS - 1, MIN_BACKOFF)   // minus 1 because backoff takes number of retries
							.maxBackoff(MAX_BACKOFF)
							.jitter(JITTER_FACTOR)
							.filter(throwable -> isRetryable(throwable))
							.onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> retrySignal.failure())
					)
					.block();
//					.subscribe(response -> System.out.println(response),
//							onerror -> System.out.println(Thread.currentThread().getName() + onerror));
			return ResponseEntity.ok("Done");
		} catch (WebClientResponseException webClientResponseException) {
			return new ResponseEntity<>(webClientResponseException.getStatusText(), webClientResponseException.getStatusCode());
		}
	}

	private boolean isRetryable(Throwable t) {
		// Retry on server-side errors (5xx) and network/IO/connectivity issues
		if (t instanceof WebClientResponseException) {
			WebClientResponseException wcre = (WebClientResponseException) t;
			return wcre.getStatusCode().is5xxServerError(); // retry on 5xx only
		}
		// WebClientRequestException is thrown on I/O errors (connect timeout, DNS, connection refused)
		if (t instanceof WebClientRequestException) {
			return true;
		}
		// Add other retryable exception checks if needed (e.g. TimeoutException, IOException)
		return false;
	}
}
