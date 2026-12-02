package dev.coding.akly.carts;

import dev.coding.akly.carts.dto.AddCartItemRequestDto;
import dev.coding.akly.carts.dto.CartResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/carts/cartitems")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponseDto addCartItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddCartItemRequestDto dto
    ) {
        return cartService.addCartItem(userDetails.getUsername(), dto);
    }

    @GetMapping("/carts")
    public CartResponseDto getCart(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return cartService.getCart(userDetails.getUsername());
    }

    @DeleteMapping("/carts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCart(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        cartService.deleteCart(userDetails.getUsername());
    }
}
