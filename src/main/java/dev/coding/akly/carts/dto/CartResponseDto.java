package dev.coding.akly.carts.dto;

import dev.coding.akly.cartitems.CartItemResponseDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartResponseDto {

    private UUID id;

    private List<CartItemResponseDto> cartItems;
}
