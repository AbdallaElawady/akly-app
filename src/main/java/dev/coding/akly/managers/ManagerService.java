package dev.coding.akly.managers;

import dev.coding.akly.exceptions.*;
import dev.coding.akly.managers.dto.CreateManagerRequestDto;
import dev.coding.akly.managers.dto.CreateManagerResponseDto;
import dev.coding.akly.restaurants.RestaurantService;
import dev.coding.akly.roles.Role;
import dev.coding.akly.roles.RoleRepository;
import dev.coding.akly.users.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManagerService {

    private final ManagerRepository managerRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserService userService;
    private final RestaurantService restaurantService;

    private final UserMapper userMapper;
    private final ManagerMapper managerMapper;

    @Transactional
    public CreateManagerResponseDto createManager(
            CreateManagerRequestDto dto
    ) {
        userService.assertEmailAvailable(dto.getEmail());

        User user = userMapper.fromUserRegisterDto(dto);
        Role role = roleRepository.findByName(UserRole.MANAGER)
                .orElseThrow(
                        () -> new RoleNotFoundException("role not found.")
                );
        user.setRole(role);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        Manager manager = new Manager();
        manager.setUser(savedUser);
        Manager savedManager = managerRepository.save(manager);

        return managerMapper.toCreateManagerResponseDto(savedManager);
    }

    @Transactional
    public void deleteManager(
            String authEmail,
            UUID managerId
    ) {
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(
                        () -> new ManagerNotFoundException("manager not found.")
                );

        if (
                !manager.getUser().getId().equals(managerId) ||
                !manager.getUser().getRole().getName().equals(UserRole.ADMIN)
        ) {
            throw new ForbiddenOperationException("You are not authorized to perform this action");
        }

        userService.deleteUserById(managerId);
        restaurantService.deleteRestaurant(authEmail, manager.getRestaurant().getId());
    }
}
