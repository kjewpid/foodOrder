package se.yrgo.frontend.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.client.RestClient;
import se.yrgo.frontend.exception.OrderServiceUnavailableException;

import java.util.List;
import java.util.Map;

@Component
public class OrderClient {
    private final RestClient restClient;

    public OrderClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${order-service.password}") String password) {

        this.restClient = builder.clone()
                .baseUrl("http://order-service")
                .defaultHeaders(headers ->
                        headers.setBasicAuth("frontend", password))
                .build();
    }

    @CircuitBreaker(
            name = "orderService",
            fallbackMethod = "getOrdersFallback"
    )
    public List<Map<String, Object>> getOrdersByUserId(Long userId) {
        return restClient.get()
                .uri("/api/orders/user/{userId}", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public List<Map<String, Object>> getOrdersFallback(
            Long userId, Throwable throwable
    ) {
        System.out.println("OrderService fallback: "
                + throwable.getClass().getSimpleName());
        throw new OrderServiceUnavailableException(throwable);
    }


}
