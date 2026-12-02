package dev.coding.akly.carts;

import dev.coding.akly.cartitems.CartItemMapper;
import dev.coding.akly.carts.dto.CartResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CartMapper {

    private final CartItemMapper cartItemMapper;

    public CartResponseDto toCartResponseDto(
            Cart cart
    ) {
        CartResponseDto cartResponseDto = new CartResponseDto();

        cartResponseDto.setId(cart.getId());

        cartResponseDto.setCartItems(
                cart.getCartItems()
                        .stream()
                        .map(cartItemMapper::toCartItemResponseDto)
                        .toList()
        );

        return cartResponseDto;
    }
}
