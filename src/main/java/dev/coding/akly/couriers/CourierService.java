package dev.coding.akly.couriers;

import dev.coding.akly.couriers.dto.CreateCourierResponseDto;
import dev.coding.akly.exceptions.ForbiddenOperationException;
import dev.coding.akly.exceptions.ResourceAlreadyExistsException;
import dev.coding.akly.exceptions.RoleNotFoundException;
import dev.coding.akly.restaurants.Restaurant;
import dev.coding.akly.restaurants.RestaurantRepository;
import dev.coding.akly.roles.Role;
import dev.coding.akly.roles.RoleRepository;
import dev.coding.akly.users.*;
import dev.coding.akly.users.dtos.UserRegisterDto;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourierService {


    private final CourierRepository courierRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final RestaurantRepository restaurantRepository;
    private final CourierMapper courierMapper;

    private final UserMapper userMapper;

    @Transactional
    public CreateCourierResponseDto createCourier(
            String managerEmail,
            UUID restaurantId,
            @Valid UserRegisterDto dto
    ) {
        userService.assertEmailAvailable(dto.getEmail());

        User user = userMapper.fromUserRegisterDto(dto);
        Role role = roleRepository.findByName(UserRole.COURIER)
                .orElseThrow(
                        () -> new RoleNotFoundException("role not found.")
                );
        user.setRole(role);
        user.setEnabled(true);
        user = userRepository.save(user);

        Restaurant restaurant = restaurantRepository.findByIdAndManagerEmail(
                restaurantId,
                managerEmail
        ).orElseThrow(() -> new ForbiddenOperationException("You are not authorized to perform this action"));

        Courier toSaveCourier = new Courier();
        toSaveCourier.setUser(user);
        toSaveCourier.setRestaurant(restaurant);

        Courier savedCourier = courierRepository.save(toSaveCourier);

        return courierMapper.toCreateCourierResponseDto(savedCourier);
    }
}
