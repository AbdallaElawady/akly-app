package dev.coding.akly.cartitems;

import dev.coding.akly.products.dto.ProductResponseDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponseDto {

    private UUID id;

    private ProductResponseDto product;

    private Integer quantity;
}
