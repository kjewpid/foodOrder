package se.yrgo.restaurant_service.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.restaurant_service.dto.CreateProductDto;
import se.yrgo.restaurant_service.dto.ProductDto;
import se.yrgo.restaurant_service.entity.Product;
import se.yrgo.restaurant_service.entity.Restaurant;
import se.yrgo.restaurant_service.exception.ProductWithIdNotFoundException;
import se.yrgo.restaurant_service.exception.RestaurantWithIdNotFoundException;
import se.yrgo.restaurant_service.messaging.MessageProducer;
import se.yrgo.restaurant_service.repository.ProductRepository;
import se.yrgo.restaurant_service.repository.RestaurantRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final RestaurantRepository restaurantRepository;
    private final MessageProducer messageProducer;

    public ProductService(ProductRepository productRepository,
                          RestaurantRepository restaurantRepository,
                          MessageProducer messageProducer) {
        this.productRepository = productRepository;
        this.restaurantRepository = restaurantRepository;
        this.messageProducer = messageProducer;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getProductsByRestaurantId(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantWithIdNotFoundException(restaurantId);
        }

        return productRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(ProductService::convertToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductWithIdNotFoundException(id));

        return convertToDto(product);
    }

    @Transactional
    public ProductDto createProduct(Long restaurantId, CreateProductDto dto) {
        validate(dto);

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantWithIdNotFoundException(restaurantId));

        Product product = new Product();
        copyFields(dto, product);
        restaurant.addProduct(product);

        Product savedProduct = productRepository.save(product);

        messageProducer.sendMessage(
                "product.created",
                savedProduct.getId().toString()
        );

        return convertToDto(savedProduct);
    }

    @Transactional
    public ProductDto updateProduct(Long id, CreateProductDto dto) {
        validate(dto);

        Product oldProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductWithIdNotFoundException(id));

        copyFields(dto, oldProduct);

        Product updatedProduct = productRepository.save(oldProduct);

        messageProducer.sendMessage(
                "product.updated",
                updatedProduct.getId().toString()
        );

        return convertToDto(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductWithIdNotFoundException(id));

        // Ta bort produkten via restaurangen (orphanRemoval raderar den)
        product.getRestaurant().getProducts().remove(product);

        messageProducer.sendMessage(
                "product.deleted",
                id.toString()
        );
    }

    // Help methods

    private void validate(CreateProductDto dto) {
        if (dto == null || dto.name() == null || dto.name().isBlank()) {
            throw new IllegalArgumentException("Product name can not be empty");
        }

        if (dto.price() == null || dto.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be zero or greater");
        }

        if (dto.category() == null) {
            throw new IllegalArgumentException("Category can not be null");
        }
    }

    private void copyFields(CreateProductDto dto, Product product) {
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setCategory(dto.category());
        product.setAvailable(dto.available() == null || dto.available());
    }

    // Convert to DTO:s

    static ProductDto convertToDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.isAvailable(),
                product.getRestaurant().getId(),
                product.getRestaurant().getName()
        );
    }
}
