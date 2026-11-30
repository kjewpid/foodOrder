package se.yrgo.restaurant_service.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.restaurant_service.dto.CreateRestaurantDto;
import se.yrgo.restaurant_service.dto.ProductDto;
import se.yrgo.restaurant_service.dto.RestaurantDto;
import se.yrgo.restaurant_service.entity.Restaurant;
import se.yrgo.restaurant_service.exception.RestaurantWithIdNotFoundException;
import se.yrgo.restaurant_service.messaging.MessageProducer;
import se.yrgo.restaurant_service.repository.RestaurantRepository;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MessageProducer messageProducer;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             MessageProducer messageProducer) {
        this.restaurantRepository = restaurantRepository;
        this.messageProducer = messageProducer;
    }

    @Transactional(readOnly = true)
    public List<RestaurantDto> getAllRestaurants(String city, String cuisine) {
        List<Restaurant> restaurants;

        if (city != null && !city.isBlank()) {
            restaurants = restaurantRepository.findByCityIgnoreCase(city);
        } else if (cuisine != null && !cuisine.isBlank()) {
            restaurants = restaurantRepository.findByCuisineIgnoreCase(cuisine);
        } else {
            restaurants = restaurantRepository.findAll();
        }

        return restaurants.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantDto getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantWithIdNotFoundException(id));

        return convertToDto(restaurant);
    }

    @Transactional
    public RestaurantDto createRestaurant(CreateRestaurantDto dto) {
        validate(dto);

        if (restaurantRepository.existsByNameIgnoreCase(dto.name())) {
            throw new IllegalArgumentException(
                    "Restaurant with name " + dto.name() + " already exists!");
        }

        Restaurant restaurant = new Restaurant();
        copyFields(dto, restaurant);

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        messageProducer.sendMessage(
                "restaurant.created",
                savedRestaurant.getId().toString()
        );

        return convertToDto(savedRestaurant);
    }

    @Transactional
    public RestaurantDto updateRestaurant(Long id, CreateRestaurantDto dto) {
        validate(dto);

        Restaurant oldRestaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantWithIdNotFoundException(id));

        if (!oldRestaurant.getName().equalsIgnoreCase(dto.name())
                && restaurantRepository.existsByNameIgnoreCase(dto.name())) {
            throw new IllegalArgumentException(
                    "Restaurant with name " + dto.name() + " already exists!");
        }

        copyFields(dto, oldRestaurant);

        Restaurant updatedRestaurant = restaurantRepository.save(oldRestaurant);

        messageProducer.sendMessage(
                "restaurant.updated",
                updatedRestaurant.getId().toString()
        );

        return convertToDto(updatedRestaurant);
    }

    @Transactional
    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new RestaurantWithIdNotFoundException(id);
        }

        restaurantRepository.deleteById(id);

        messageProducer.sendMessage(
                "restaurant.deleted",
                id.toString()
        );
    }

    // Help methods

    private void validate(CreateRestaurantDto dto) {
        if (dto == null || dto.name() == null || dto.name().isBlank()) {
            throw new IllegalArgumentException("Restaurant name can not be empty");
        }
    }

    private void copyFields(CreateRestaurantDto dto, Restaurant restaurant) {
        restaurant.setName(dto.name());
        restaurant.setDescription(dto.description());
        restaurant.setCuisine(dto.cuisine());
        restaurant.setStreetName(dto.streetName());
        restaurant.setCity(dto.city());
        restaurant.setPhoneNumber(dto.phoneNumber());
        restaurant.setOpeningHours(dto.openingHours());
    }

    // Convert to DTO:s

    private RestaurantDto convertToDto(Restaurant restaurant) {
        List<ProductDto> products = restaurant.getProducts()
                .stream()
                .map(ProductService::convertToDto)
                .toList();

        return new RestaurantDto(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getCuisine(),
                restaurant.getStreetName(),
                restaurant.getCity(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningHours(),
                products
        );
    }
}
