package dev.coding.akly.cashiers;

import dev.coding.akly.cashiers.dto.CreateCashierResponseDto;
import dev.coding.akly.users.dtos.UserRegisterDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CashierController {

    private final CashierService cashierService;

    @PostMapping("/restaurants/{restaurantId}/cashiers")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateCashierResponseDto createCashier(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("restaurantId") UUID restaurantId,
            @Valid @RequestBody UserRegisterDto dto
    ) {
        return cashierService.createCashier(userDetails.getUsername(), restaurantId, dto);
    }
}
