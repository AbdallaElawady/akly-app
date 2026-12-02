package dev.coding.akly.orders;

import dev.coding.akly.cartitems.CartItem;
import dev.coding.akly.carts.Cart;
import dev.coding.akly.carts.CartRepository;
import dev.coding.akly.cashiers.CashierRepository;
import dev.coding.akly.couriers.CourierRepository;
import dev.coding.akly.customers.Customer;
import dev.coding.akly.customers.CustomerRepository;
import dev.coding.akly.exceptions.*;
import dev.coding.akly.orders.dto.OrderResponseDto;
import dev.coding.akly.products.Product;
import dev.coding.akly.products.ProductRepository;
import dev.coding.akly.restaurants.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    private final UUID userId = UUID.randomUUID();
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CashierRepository cashierRepository;
    @Mock
    private CourierRepository courierRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private OrderMapper orderMapper;
    @InjectMocks
    private OrderService orderService; // This is what we want to test
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void init() {
        restaurant = new Restaurant();
        restaurant.setId(UUID.randomUUID());
        customer = new Customer();
    }

    private Product product(int price, int stock, boolean active, boolean available) {
        Product p = new Product();
        p.setId(UUID.randomUUID());
        p.setName("item-" + p.getId());
        p.setQuantity(stock);
        p.setPrice(price);
        p.setIsActive(active);
        p.setIsAvailable(available);
        p.setDescription(p.getId() + " description");

        return p;
    }

    private CartItem item(Product p, int qty) {
        CartItem ci = new CartItem();
        ci.setId(UUID.randomUUID());
        ci.setProduct(p);
        ci.setQuantity(qty);

        return ci;
    }

    private Cart cart(CartItem... items) {
        Cart cart = new Cart();
        cart.setId(UUID.randomUUID());
        cart.setCartItems(Set.of(items));
        cart.setCustomer(customer);

        return cart;
    }

    private void stubLock(Product... products) {
        Set<UUID> ids = Arrays.stream(products).map(Product::getId).collect(Collectors.toSet());
        when(productRepository.findAllForUpdate(ids)).thenReturn(List.of(products));
    }


    @Nested
    @DisplayName("Create Order Tests")
    class CreateOrderTests {

        @Test
        void createOrder_shouldCreateOrderAndReserveStock_whenCartIsValid() {
            Product burger = product(50, 10, true, true);
            Product fries = product(30, 5, true, true);
            Cart cart = cart(item(burger, 2), item(fries, 1));

            // When
            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            stubLock(burger, fries);
            OrderResponseDto dto = new OrderResponseDto();
            when(orderMapper.toOrderResponseDto(any(Order.class))).thenReturn(dto);

            OrderResponseDto result = orderService.createOrder(userId);
            assertThat(result).isSameAs(dto);

            ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(captor.capture());
            Order saved = captor.getValue();

            assertThat(saved.getTotalPrice()).isEqualTo(2 * 50 + 30);
            assertThat(saved.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(saved.getCustomer()).isSameAs(customer);
            assertThat(saved.getOrderItems()).hasSize(2)
                    .allSatisfy(oi -> assertThat(oi.getOrder()).isSameAs(saved));
            assertThat(burger.getQuantity()).isEqualTo(8);
            assertThat(fries.getQuantity()).isEqualTo(4);

            verify(cartRepository).delete(cart);
        }

        @Test
        void createOrder_shouldSnapshotUnitPrice_onEveryOrderItem() {
            Product fries = product(30, 5, true, true);
            Cart cart = cart(item(fries, 3));

            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            stubLock(fries);

            orderService.createOrder(userId);
            fries.setPrice(50);
            productRepository.save(fries);

            ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(captor.capture());

            assertEquals(30, captor.getValue().getOrderItems().getFirst().getUnitPrice());
            assertEquals(3, captor.getValue().getOrderItems().getFirst().getQuantity());

            verify(cartRepository).delete(any());
            verify(orderRepository).save(any());
        }

        @Test
        void createOrder_shouldThrow_whenCartNotFound() {
            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.empty());
            assertThrows(CartNotFoundException.class, () -> orderService.createOrder(userId));
            verifyNoInteractions(productRepository, orderRepository);
        }

        @Test
        void createOrder_shouldThrow_whenCartIsEmpty() {
            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart()));
            assertThrows(EmptyCartException.class, () -> orderService.createOrder(userId));
            verifyNoInteractions(productRepository, orderRepository);
        }

        @Test
        void createOrder_shouldThrow_whenProductNotLongerExists() {
            Product burger = product(50, 10, true, true);
            Product fries = product(30, 5, true, true);
            Cart cart = cart(item(burger, 3), item(fries, 1));

            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            when(productRepository.findAllForUpdate(Set.of(burger.getId(), fries.getId())))
                    .thenReturn(List.of(burger));

            assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(userId));

            verify(cartRepository, never()).delete(any());
            verify(orderRepository, never()).save(any());
        }

        @Test
        void createOrder_shouldThrow_whenProductIsInactive() {
            Product burger = product(50, 10, true, true);
            Product fries = product(30, 5, false, true);
            Cart cart = cart(item(burger, 3), item(fries, 1));

            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            stubLock(burger, fries);

            assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(userId));

            verify(cartRepository, never()).delete(any());
            verify(orderRepository, never()).save(any());
        }

        @Test
        void createOrder_shouldThrow_whenProductIsUnavailable() {
            Product burger = product(50, 10, true, true);
            Product fries = product(30, 5, true, false);
            Cart cart = cart(item(burger, 3), item(fries, 1));

            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            stubLock(burger, fries);

            assertThrows(OutOfStockException.class, () -> orderService.createOrder(userId));

            verify(cartRepository, never()).delete(any());
            verify(orderRepository, never()).save(any());
        }

        @Test
        void createOrder_shouldThrow_whenQuantityExceedStock() {
            Product fries = product(30, 5, true, true);
            Cart cart = cart(item(fries, 6));

            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            stubLock(fries);

            assertThrows(InsufficientQuantityException.class, () -> orderService.createOrder(userId));

            assertEquals(5, fries.getQuantity());

            verify(cartRepository, never()).delete(any());
            verify(orderRepository, never()).save(any());
        }

        @Test
        void createOrder_shouldCreateOrderAndReserveStock_WhenOrderingExactlyTheRemainingStock() {
            Product burger = product(50, 10, true, true);
            Product fries = product(30, 5, true, true);
            Cart cart = cart(item(burger, 3), item(fries, 5));

            when(cartRepository.findByCustomerIdWithItems(userId)).thenReturn(Optional.of(cart));
            stubLock(burger, fries);

            orderService.createOrder(userId);

            verify(cartRepository, times(1)).delete(any());
            verify(orderRepository, times(1)).save(any());

            assertEquals(0, fries.getQuantity());
            assertEquals(7, burger.getQuantity());
        }
    }

    @Nested
    @DisplayName("Get Customer Orders Tests")
    class GetOrdersByCustomerTests {

        private final Pageable pageable = PageRequest.of(0, 10);

        @Test
        void getCustomerOrders_ShouldReturnPage_whenCustomerExists() {
            Order o1 = new Order();
            Order o2 = new Order();
            o1.setStatus(OrderStatus.PENDING);
            o2.setStatus(OrderStatus.PENDING);

            OrderResponseDto d1 = new OrderResponseDto();
            OrderResponseDto d2 = new OrderResponseDto();

            Page<Order> page = new PageImpl<>(List.of(o1, o2), pageable, 25);

            when(orderRepository.findByCustomerIdAndStatus(userId, OrderStatus.PENDING, pageable))
                    .thenReturn(page);
            when(orderMapper.toOrderResponseDto(o1)).thenReturn(d1);
            when(orderMapper.toOrderResponseDto(o2)).thenReturn(d2);


            Page<OrderResponseDto> result = orderService.getOrdersByCustomer(userId, OrderStatus.PENDING, pageable);

            assertEquals(result.getTotalElements(), page.getTotalElements());
            assertThat(result.getContent()).containsExactly(d1, d2);
        }

        @Test
        void getOrderByCustomer_shouldReturnAllCustomerOrders_WhenNoStatusGiven() {
            Order o1 = new Order();
            Order o2 = new Order();
            Order o3 = new Order();
            o1.setStatus(OrderStatus.PENDING);
            o2.setStatus(OrderStatus.ACCEPTED);
            o3.setStatus(OrderStatus.CANCELLED);

            OrderResponseDto d1 = new OrderResponseDto();
            OrderResponseDto d2 = new OrderResponseDto();
            OrderResponseDto d3 = new OrderResponseDto();

            Page<Order> page = new PageImpl<>(List.of(o1, o2, o3), pageable, 25);

            when(orderRepository.findByCustomerIdAndStatus(userId, null, pageable))
                    .thenReturn(page);
            when(orderMapper.toOrderResponseDto(o1)).thenReturn(d1);
            when(orderMapper.toOrderResponseDto(o2)).thenReturn(d2);
            when(orderMapper.toOrderResponseDto(o3)).thenReturn(d3);

            Page<OrderResponseDto> result = orderService.getOrdersByCustomer(userId, null, pageable);

            assertEquals(result.getTotalElements(), page.getTotalElements());
            assertThat(result.getContent()).containsExactly(d1, d2, d3);
        }
    }
}