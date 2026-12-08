package se.yrgo.order_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import se.yrgo.order_service.dto.ProductDTO;
import se.yrgo.order_service.exception.ProductUnavailableException;
import se.yrgo.order_service.exception.RestaurantServiceUnavailableException;

@Component
public class RestaurantClient {

    private final RestClient restClient;

    public RestaurantClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${restaurant-service.password}") String password) {

        this.restClient = builder.clone()
                .baseUrl("http://restaurant-service")
                .defaultHeaders(headers -> headers.setBasicAuth("frontend", password))
                .build();
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "getProductFallback")
    public ProductDTO getProduct(Long productId) {
        return restClient.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .body(ProductDTO.class);
    }

    // Fallbacks

    public ProductDTO getProductFallback(Long productId, Throwable throwable) {
        if (throwable instanceof HttpClientErrorException.NotFound) {
            throw new ProductUnavailableException(productId);
        }

        System.out.println("RestaurantService fallback: "
                + throwable.getClass().getSimpleName());
        throw new RestaurantServiceUnavailableException(throwable);
    }
}
