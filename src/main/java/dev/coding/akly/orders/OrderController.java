package dev.coding.akly.orders;

import dev.coding.akly.orders.dto.DispatchOrderRequestDto;
import dev.coding.akly.orders.dto.OrderResponseDto;
import dev.coding.akly.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDto createOrder(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable(name = "restaurantId") UUID restaurantId
    ) {
        return orderService.createOrder(
                securityUser.getId()
        );
    }

    @PatchMapping("/restaurants/{restaurantId}/orders/{orderId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void acceptOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable(name = "restaurantId") UUID restaurantId,
            @PathVariable(name = "orderId") UUID orderId
    ) {
        orderService.acceptOrder(userDetails.getUsername(), restaurantId, orderId);
    }

    @PatchMapping("/restaurants/{restaurantId}/orders/{orderId}/dispatch")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public OrderResponseDto dispatchOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable(name = "restaurantId") UUID restaurantId,
            @PathVariable(name = "orderId") UUID orderId,
            @Valid @RequestBody DispatchOrderRequestDto dto
    ) {
        return orderService.dispatchOrder(userDetails.getUsername(), restaurantId, orderId, dto.getCourierId());
    }

    @PatchMapping("/orders/{orderId}/deliver")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deliverOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable(name = "orderId") UUID orderId
    ) {
        orderService.deliverOrder(userDetails.getUsername(), orderId);
    }

    @PatchMapping("/restaurants/{restaurantId}/orders/{orderId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable(name = "restaurantId") UUID restaurantId,
            @PathVariable(name = "orderId") UUID orderId
    ) {
        orderService.cancelOrder(userDetails.getUsername(), restaurantId, orderId);
    }

    @GetMapping("/restaurants/{restaurantId}/orders")
    public Page<OrderResponseDto> getRestaurantOrders(
            @PageableDefault(page = 0, size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable(name = "restaurantId") UUID restaurantId
    ) {
        return orderService.getRestaurantOrders(userDetails.getUsername(), restaurantId, pageable);
    }

    @GetMapping("/orders")
    public Page<OrderResponseDto> getOrdersByCustomer(
            @AuthenticationPrincipal SecurityUser securityUser,
            @RequestParam(value = "status", required = false) OrderStatus status,
            @PageableDefault Pageable pageable
    ) {
        return orderService.getOrdersByCustomer(securityUser.getId(), status, pageable);
    }
}
