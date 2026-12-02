package dev.coding.akly.cashiers;

import dev.coding.akly.cashiers.dto.CreateCashierResponseDto;
import io.jsonwebtoken.security.PublicJwkBuilder;
import org.springframework.stereotype.Component;

@Component
public class CashierMapper {

    public CreateCashierResponseDto toCreateCashierResponseDto(
            Cashier cashier
    ) {
        CreateCashierResponseDto dto = new CreateCashierResponseDto();
        dto.setId(cashier.getId());
        dto.setRestaurantId(cashier.getRestaurant().getId());
        dto.setName(cashier.getUser().getName());
        dto.setEmail(cashier.getUser().getEmail());

        return dto;
    }
}
