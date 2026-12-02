package dev.coding.akly.cartitems;

import dev.coding.akly.carts.Cart;
import dev.coding.akly.carts.dto.AddCartItemRequestDto;
import dev.coding.akly.products.Product;
import dev.coding.akly.products.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CartItemMapper {

    private final ProductMapper productMapper;

    public CartItem fromAddCartItemRequestDto(
            AddCartItemRequestDto dto,
            Cart cart,
            Product product
    ) {
        CartItem cartItem = new CartItem();
        cartItem.setQuantity(dto.getQuantity());
        cartItem.setProduct(product);
        cartItem.setCart(cart);

        return cartItem;
    }


    public CartItemResponseDto toCartItemResponseDto(CartItem cartItem) {
        CartItemResponseDto dto = new CartItemResponseDto();
        dto.setId(cartItem.getId());
        dto.setQuantity(cartItem.getQuantity());
        dto.setProduct(
                productMapper.toProductResponseDto(cartItem.getProduct())
        );

        return dto;
    }
}
