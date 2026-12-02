package dev.coding.akly.couriers;

import dev.coding.akly.couriers.dto.CreateCourierResponseDto;
import dev.coding.akly.users.dtos.UserRegisterDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class CouriersController {

    private final CourierService courierService;

    @PostMapping("/restaurants/{restaurantId}/couriers")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateCourierResponseDto createCourier(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable(name = "restaurantId") UUID restaurantId,
            @Valid @RequestBody UserRegisterDto userRegisterDto
    ) {
        return courierService.createCourier(userDetails.getUsername(), restaurantId, userRegisterDto);
    }

    // TODO: get restaurant couriers

    // TODO: get courier data

    // TODO: update courier

    // TODO: delete courier
}
