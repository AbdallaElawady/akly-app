package dev.coding.akly.customers;

import dev.coding.akly.customers.dto.CreateCustomerResponseDto;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CreateCustomerResponseDto toCreateCustomerResponseDto(
            Customer customer
    ) {
        CreateCustomerResponseDto dto = new CreateCustomerResponseDto();
        dto.setId(customer.getId());
        dto.setName(customer.getUser().getName());
        dto.setEmail(customer.getUser().getEmail());
        dto.setRole(customer.getUser().getRole().getName().name());

        return dto;
    }
}
