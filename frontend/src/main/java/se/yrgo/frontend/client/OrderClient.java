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
                                .defaultHeaders(headers -> headers.setBasicAuth("frontend", password))
                                .build();
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "getOrdersByUserIdFallback")
        public List<Map<String, Object>> getOrdersByUserId(Long userId) { // gör om till OrderDTO
                return restClient.get()
                                .uri("/api/orders/user/{userId}", userId)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "getOrderByIdFallback")
        public Map<String, Object> getOrderById(Long id) {
                return restClient.get()
                                .uri("/api/orders/{id}", id)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "createOrderFallback")
        public List<Map<String, Object>> createOrder(Map<String, Object> order) {
                return restClient.post()
                                .uri("/api/orders")
                                .body(order)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "getAllOrdersFallback")
        public List<Map<String, Object>> getAllOrders() {
                return restClient.get()
                                .uri("/api/orders")
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "updateOrderStatusFallback")
        public Map<String, Object> updateOrderStatus(
                        Long id, String status) {

                return restClient.patch()
                                .uri(uriBuilder -> uriBuilder
                                                .path("/api/orders/{id}/status")
                                                .queryParam("status", status)
                                                .build(id))
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "deleteOrderByOrderIdFallback")
        public void deleteOrderByOrderId(Long id) {
                restClient.delete()
                                .uri("/api/orders/{id}", id)
                                .retrieve()
                                .toBodilessEntity();
        }

        // Fallbacks

        public Map<String, Object> getOrderByIdFallback(
                        Long id, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public Map<String, Object> createOrderFallback(
                        Map<String, Object> order, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public List<Map<String, Object>> getAllOrdersFallback(
                        Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public List<Map<String, Object>> getOrdersByUserIdFallback(
                        Long userId, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public Map<String, Object> updateOrderStatusFallback(
                        Long id, String status, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public void deleteOrderByOrderIdFallback(
                        Long id, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

}
