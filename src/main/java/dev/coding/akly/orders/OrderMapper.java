package dev.coding.akly.orders;

import dev.coding.akly.orderitems.OrderItemMapper;
import dev.coding.akly.orderitems.dto.OrderItemResponseDto;
import dev.coding.akly.orders.dto.OrderResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final OrderItemMapper orderItemMapper;

    public OrderResponseDto toOrderResponseDto(
            Order order
    ) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setId(order.getId());
        dto.setStatus(order.getStatus().toString());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setRestaurantId(order.getRestaurant().getId());

        return dto;
    }
}
