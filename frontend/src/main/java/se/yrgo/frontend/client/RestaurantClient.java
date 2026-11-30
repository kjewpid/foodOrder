package se.yrgo.frontend.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import se.yrgo.frontend.exception.RestaurantServiceUnavailableException;

import java.util.List;
import java.util.Map;

@Component
public class RestaurantClient {
    private final RestClient restClient;

    public RestaurantClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${restaurant-service.password}") String password) {

        this.restClient = builder.clone()
                .baseUrl("http://restaurant-service")
                .defaultHeaders(headers ->
                        headers.setBasicAuth("frontend", password))
                .build();
    }

    // Restauranger

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "getAllRestaurantsFallback")
    public List<Map<String, Object>> getAllRestaurants() {
        return restClient.get()
                .uri("/api/restaurants")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "getRestaurantFallback")
    public Map<String, Object> getRestaurant(Long restaurantId) {
        return restClient.get()
                .uri("/api/restaurants/{id}", restaurantId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "createRestaurantFallback")
    public void createRestaurant(Map<String, Object> restaurant) {
        restClient.post()
                .uri("/api/restaurants")
                .body(restaurant)
                .retrieve()
                .toBodilessEntity();
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "updateRestaurantFallback")
    public void updateRestaurant(Long restaurantId, Map<String, Object> restaurant) {
        restClient.put()
                .uri("/api/restaurants/{id}", restaurantId)
                .body(restaurant)
                .retrieve()
                .toBodilessEntity();
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "deleteRestaurantFallback")
    public void deleteRestaurant(Long restaurantId) {
        restClient.delete()
                .uri("/api/restaurants/{id}", restaurantId)
                .retrieve()
                .toBodilessEntity();
    }

    // Produkter

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "createProductFallback")
    public void createProduct(Long restaurantId, Map<String, Object> product) {
        restClient.post()
                .uri("/api/restaurants/{id}/products", restaurantId)
                .body(product)
                .retrieve()
                .toBodilessEntity();
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "updateProductFallback")
    public void updateProduct(Long productId, Map<String, Object> product) {
        restClient.put()
                .uri("/api/products/{id}", productId)
                .body(product)
                .retrieve()
                .toBodilessEntity();
    }

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "deleteProductFallback")
    public void deleteProduct(Long productId) {
        restClient.delete()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .toBodilessEntity();
    }

    // Fallback methods

    public List<Map<String, Object>> getAllRestaurantsFallback(
            Throwable throwable) {
        throw handleFailure(throwable);
    }

    public Map<String, Object> getRestaurantFallback(
            Long restaurantId, Throwable throwable) {
        throw handleFailure(throwable);
    }

    public void createRestaurantFallback(
            Map<String, Object> restaurant, Throwable throwable) {
        throw handleFailure(throwable);
    }

    public void updateRestaurantFallback(
            Long restaurantId, Map<String, Object> restaurant,
            Throwable throwable) {
        throw handleFailure(throwable);
    }

    public void deleteRestaurantFallback(
            Long restaurantId, Throwable throwable) {
        throw handleFailure(throwable);
    }

    public void createProductFallback(
            Long restaurantId, Map<String, Object> product,
            Throwable throwable) {
        throw handleFailure(throwable);
    }

    public void updateProductFallback(
            Long productId, Map<String, Object> product,
            Throwable throwable) {
        throw handleFailure(throwable);
    }

    public void deleteProductFallback(
            Long productId, Throwable throwable) {
        throw handleFailure(throwable);
    }

    private RuntimeException handleFailure(Throwable throwable) {

        if (throwable instanceof HttpClientErrorException exception) {
            return exception;
        }

        System.out.println("RestaurantService fallback: "
                + throwable.getClass().getSimpleName());

        return new RestaurantServiceUnavailableException(throwable);
    }
}
