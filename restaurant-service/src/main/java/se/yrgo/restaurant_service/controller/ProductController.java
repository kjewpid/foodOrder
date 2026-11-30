package se.yrgo.restaurant_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.yrgo.restaurant_service.dto.CreateProductDto;
import se.yrgo.restaurant_service.dto.ProductDto;
import se.yrgo.restaurant_service.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/restaurants/{restaurantId}/products")
    public ResponseEntity<List<ProductDto>> getProductsByRestaurantId(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(
                productService.getProductsByRestaurantId(restaurantId));
    }

    @PostMapping("/restaurants/{restaurantId}/products")
    public ResponseEntity<ProductDto> createProduct(
            @PathVariable Long restaurantId,
            @RequestBody CreateProductDto dto) {

        ProductDto createdProduct =
                productService.createProduct(restaurantId, dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdProduct);
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductDto> getProductById(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                productService.getProductById(productId));
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long productId,
            @RequestBody CreateProductDto dto) {

        return ResponseEntity.ok(
                productService.updateProduct(productId, dto));
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId) {

        productService.deleteProduct(productId);

        return ResponseEntity.noContent().build();
    }
}
