package se.yrgo.frontend.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import se.yrgo.frontend.dto.CreateOrderDTO;
import se.yrgo.frontend.dto.OrderDTO;
import se.yrgo.frontend.exception.OrderServiceUnavailableException;

import java.util.List;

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
        public List<OrderDTO> getOrdersByUserId(Long userId) {
                return restClient.get()
                                .uri("/api/orders/user/{userId}", userId)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "getOrderByIdFallback")
        public OrderDTO getOrderById(Long id) {
                return restClient.get()
                                .uri("/api/orders/{id}", id)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "createOrderFallback")
        public OrderDTO createOrder(CreateOrderDTO order) {
                return restClient.post()
                                .uri("/api/orders")
                                .body(order)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "getAllOrdersFallback")
        public List<OrderDTO> getAllOrders() {
                return restClient.get()
                                .uri("/api/orders")
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });
        }

        @CircuitBreaker(name = "orderService", fallbackMethod = "updateOrderStatusFallback")
        public OrderDTO updateOrderStatus(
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

        public OrderDTO getOrderByIdFallback(
                        Long id, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public OrderDTO createOrderFallback(
                        CreateOrderDTO order, Throwable throwable) {
                if (throwable instanceof HttpClientErrorException.Conflict exception) {
                        throw exception; // En produkt är slut eller finns inte
                }

                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public List<OrderDTO> getAllOrdersFallback(
                        Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public List<OrderDTO> getOrdersByUserIdFallback(
                        Long userId, Throwable throwable) {
                System.out.println("OrderService fallback: "
                                + throwable.getClass().getSimpleName());
                throw new OrderServiceUnavailableException(throwable);
        }

        public OrderDTO updateOrderStatusFallback(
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
