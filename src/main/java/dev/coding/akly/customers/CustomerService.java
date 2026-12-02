package dev.coding.akly.customers;

import dev.coding.akly.customers.dto.CreateCustomerResponseDto;
import dev.coding.akly.exceptions.ForbiddenOperationException;
import dev.coding.akly.exceptions.CustomerNotFoundException;
import dev.coding.akly.exceptions.RoleNotFoundException;
import dev.coding.akly.roles.Role;
import dev.coding.akly.roles.RoleRepository;
import dev.coding.akly.users.*;
import dev.coding.akly.users.dtos.UserRegisterDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final RoleRepository roleRepository;

    private final UserMapper userMapper;
    private final CustomerMapper customerMapper;

    @Transactional
    public CreateCustomerResponseDto createCustomer(
            UserRegisterDto dto
    ) {
        userService.assertEmailAvailable(dto.getEmail());

        Role role = roleRepository.findByName(UserRole.CUSTOMER)
                .orElseThrow(
                        () -> new RoleNotFoundException("Role not found.")
                );

        User user = userMapper.fromUserRegisterDto(dto);
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);

        return customerMapper.toCreateCustomerResponseDto(
                customerRepository.save(customer)
        );
    }

    @Transactional
    public void deleteCustomerById(
            String authEmail,
            UUID customerId
    ) {
        User user = userRepository.findByEmail(authEmail)
                .orElseThrow(
                        () -> new CustomerNotFoundException("customer not found.")
                );

        if (
            !user.getId().equals(customerId)  &&
            !user.getRole().getName().equals(UserRole.ADMIN)
        ) {
            throw new ForbiddenOperationException("You are not authorized to perform this action");
        }

        userService.deleteUserById(customerId);
    }
}
