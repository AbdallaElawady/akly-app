package dev.coding.akly.carts;

import dev.coding.akly.cartitems.CartItem;
import dev.coding.akly.cartitems.CartItemMapper;
import dev.coding.akly.carts.dto.AddCartItemRequestDto;
import dev.coding.akly.carts.dto.CartResponseDto;
import dev.coding.akly.customers.Customer;
import dev.coding.akly.customers.CustomerRepository;
import dev.coding.akly.exceptions.*;
import dev.coding.akly.products.Product;
import dev.coding.akly.products.ProductRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;

    private final CartMapper cartMapper;
    private final CartItemMapper cartItemMapper;

    private Cart createCart(String email) {

        Customer customer = customerRepository.findByUserEmail(email)
                .orElseThrow(
                        () -> new CustomerNotFoundException("user not found.")
                );

        Cart cart = new Cart();
        cart.setCustomer(customer);
        return cart;
    }

    private void assertSameRestaurant(Cart cart, Product product) {
        cart.getCartItems().stream().findFirst().ifPresent((first) -> {
            UUID cartRestaurantId = first.getProduct().getRestaurant().getId();
            if (!cartRestaurantId.equals(product.getRestaurant().getId())) {
                throw new DifferentRestaurantException(
                        "your cart contain items from different restaurants"
                );
            }
        });
    }

    @Transactional
    public CartResponseDto addCartItem(
            String email,
            AddCartItemRequestDto dto
    ) {
        Cart cart = cartRepository.findByUserEmail(email)
                .orElseGet(() -> createCart(email));

        Product product = productRepository.findByIdAndIsActive(dto.getProductId(), true)
                .orElseThrow(
                        () -> new ProductNotFoundException("product not found.")
                );

        if (!product.getIsAvailable()) {
            throw new OutOfStockException("This product is out of stock");
        }

        if (dto.getQuantity() > product.getQuantity()) {
            throw new InsufficientQuantityException(
                    "Only " + product.getQuantity() + " of '" + product.getName() + "' available."
            );
        }

        Optional<CartItem> existingCartItem = cart.getCartItems().stream()
                .filter((item) ->
                        item.getProduct().getId().equals(product.getId())
                )
                .findFirst();

        assertSameRestaurant(cart, product);

        existingCartItem.ifPresentOrElse(
            (item) -> {
                int newQuantity = Math.addExact(dto.getQuantity(), item.getQuantity());
                if (newQuantity > product.getQuantity()) {
                    throw new InsufficientQuantityException(
                            "Only " + product.getQuantity() + " of '" + product.getName() + "' available."
                    );
                }
                item.setQuantity(newQuantity);
            },
            () -> {
                cart.addItem(cartItemMapper.fromAddCartItemRequestDto(dto, cart, product));
            }
        );

        return cartMapper.toCartResponseDto(cartRepository.save(cart));
    }

    public CartResponseDto getCart(String email) {
        Cart cart = cartRepository.findByUserEmail(email)
                .orElse(new Cart());

        return cartMapper.toCartResponseDto(cart);
    }

    @Transactional
    public void deleteCart(String email) {
        cartRepository.findByUserEmail(email).ifPresent(cartRepository::delete);
    }
}
