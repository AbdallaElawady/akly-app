package dev.coding.akly.cashiers;

import dev.coding.akly.cashiers.dto.CreateCashierResponseDto;
import dev.coding.akly.exceptions.ForbiddenOperationException;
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

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CashierService {

    private final CashierRepository cashierRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final RestaurantRepository restaurantRepository;

    private final CashierMapper cashierMapper;
    private final UserMapper userMapper;

    @Transactional
    public CreateCashierResponseDto createCashier(
            String managerEmail,
            UUID restaurantId,
            @Valid UserRegisterDto dto
    ) {
        userService.assertEmailAvailable(dto.getEmail());

        User user = userMapper.fromUserRegisterDto(dto);
        Role role = roleRepository.findByName(UserRole.CASHIER)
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

        Cashier toSaveCashier = new Cashier();
        toSaveCashier.setUser(user);
        toSaveCashier.setRestaurant(restaurant);

        Cashier savedCashier = cashierRepository.save(toSaveCashier);

        return cashierMapper.toCreateCashierResponseDto(savedCashier);
    }
}
