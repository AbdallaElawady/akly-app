package dev.coding.akly.restaurants;

import dev.coding.akly.restaurants.dto.CreateRestaurantRequestDto;
import dev.coding.akly.restaurants.dto.CreateRestaurantResponseDto;
import dev.coding.akly.restaurants.dto.RestaurantResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateRestaurantResponseDto createRestaurant(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateRestaurantRequestDto dto
    ) {
        return restaurantService.createRestaurant(userDetails.getUsername(), dto);
    }

    @DeleteMapping("/{restaurantId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRestaurant(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("restaurantId")UUID restaurantId
    ) {
        restaurantService.deleteRestaurant(userDetails.getUsername(), restaurantId);
    }

    @GetMapping("/{restaurantId}")
    public RestaurantResponseDto getRestaurant(
            @PathVariable("restaurantId") UUID restaurantId
    ) {
        return restaurantService.getRestaurant(restaurantId);
    }

    @GetMapping
    public Page<RestaurantResponseDto> getAllRestaurants(
            @PageableDefault(page = 0, size = 10) Pageable pageable
    ) {
        return restaurantService.getAllRestaurants(pageable);

    }
}
