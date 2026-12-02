package dev.coding.akly.orderitems;

import dev.coding.akly.orderitems.dto.OrderItemResponseDto;
import dev.coding.akly.products.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderItemMapper {

    private final ProductMapper productMapper;

    public OrderItemResponseDto toOrderItemResponseDto(
            OrderItem orderItem
    ) {
        OrderItemResponseDto dto = new OrderItemResponseDto();

        dto.setId(orderItem.getId());
        dto.setQuantity(orderItem.getQuantity());
        dto.setUnitPrice(orderItem.getUnitPrice());
        dto.setProduct(
                productMapper.toProductResponseDto(orderItem.getProduct())
        );

        return dto;
    }
}
