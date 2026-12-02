package dev.coding.akly.restaurants;

import dev.coding.akly.exceptions.*;
import dev.coding.akly.managers.Manager;
import dev.coding.akly.managers.ManagerRepository;
import dev.coding.akly.products.ProductRepository;
import dev.coding.akly.restaurants.dto.CreateRestaurantRequestDto;
import dev.coding.akly.restaurants.dto.CreateRestaurantResponseDto;
import dev.coding.akly.restaurants.dto.RestaurantResponseDto;
import dev.coding.akly.users.User;
import dev.coding.akly.users.UserRepository;
import dev.coding.akly.users.UserRole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ext.javatime.deser.InstantDeserializer;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ManagerRepository managerRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    private final RestaurantMapper restaurantMapper;

    @Transactional
    public CreateRestaurantResponseDto createRestaurant(
            String email,
            @Valid CreateRestaurantRequestDto dto
    ) {
        Manager manager = managerRepository.findByUserEmail(email)
                .orElseThrow(
                        () -> new ManagerNotFoundException("manager not found.")
                );

        if (manager.getRestaurant() != null) {
            throw new ResourceAlreadyExistsException("restaurant already exists");
        }

        Restaurant restaurant = restaurantMapper.fromCreateRestaurantRequestDto(dto);
        restaurant.setActive(true);
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        manager.setRestaurant(savedRestaurant);
        managerRepository.save(manager);

        return restaurantMapper.toCreateRestaurantResponseDto(savedRestaurant);
    }

    @Transactional
    public void deleteRestaurant(
            String email,
            UUID restaurantId
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new UserNotFoundException("user not found.")
                );

        boolean isAdmin = user.getRole().getName().equals(UserRole.ADMIN.name());

        if (isAdmin) {
            deactivateRestaurant(restaurantId);
            return;
        }

        Manager manager = managerRepository.findByUserEmail(email)
                .orElseThrow(
                        () -> new ManagerNotFoundException("manager not found.")
                );

        boolean isOwnRestaurant = manager.getRestaurant() != null && manager.getRestaurant().getId().equals(restaurantId);

        if (!isOwnRestaurant) {
            throw new ForbiddenOperationException("You are not authorized to perform this action");
        }

        deactivateRestaurant(restaurantId);
    }

    @Transactional
    private void deactivateRestaurant(UUID restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found")
                );

        restaurant.setActive(false);
        productRepository.deactivateAllByRestaurantId(restaurantId);
    }

    public RestaurantResponseDto getRestaurant(UUID restaurantId) {
        Restaurant restaurant = restaurantRepository.findByIdAndIsActive(restaurantId, true)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found.")
                );

        return restaurantMapper.toRestaurantResponseDto(restaurant);
    }

    public Page<RestaurantResponseDto> getAllRestaurants(
            Pageable pageable
    ) {
        Page<Restaurant> restaurants = restaurantRepository.findAllByIsActive(pageable, true);
        return restaurants
                .map(restaurantMapper::toRestaurantResponseDto);
    }
}
