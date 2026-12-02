package dev.coding.akly.restaurants;

import dev.coding.akly.restaurants.dto.CreateRestaurantRequestDto;
import dev.coding.akly.restaurants.dto.CreateRestaurantResponseDto;
import dev.coding.akly.restaurants.dto.RestaurantResponseDto;
import org.springframework.stereotype.Component;

@Component
public class RestaurantMapper {

    public Restaurant fromCreateRestaurantRequestDto(
            CreateRestaurantRequestDto dto
    ) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());

        return restaurant;
    }

    public CreateRestaurantResponseDto toCreateRestaurantResponseDto(
            Restaurant restaurant
    ) {
        CreateRestaurantResponseDto dto = new CreateRestaurantResponseDto();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());

        return dto;
    }

    public RestaurantResponseDto toRestaurantResponseDto(
            Restaurant restaurant
    ) {
        RestaurantResponseDto dto = new RestaurantResponseDto();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());

        return dto;
    }
}
