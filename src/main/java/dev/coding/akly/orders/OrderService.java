package dev.coding.akly.orders;

import dev.coding.akly.cartitems.CartItem;
import dev.coding.akly.carts.Cart;
import dev.coding.akly.carts.CartRepository;
import dev.coding.akly.cashiers.Cashier;
import dev.coding.akly.cashiers.CashierRepository;
import dev.coding.akly.couriers.Courier;
import dev.coding.akly.couriers.CourierRepository;
import dev.coding.akly.customers.Customer;
import dev.coding.akly.customers.CustomerRepository;
import dev.coding.akly.exceptions.*;
import dev.coding.akly.orderitems.OrderItem;
import dev.coding.akly.orders.dto.OrderResponseDto;
import dev.coding.akly.products.Product;
import dev.coding.akly.products.ProductRepository;
import dev.coding.akly.restaurants.Restaurant;
import dev.coding.akly.restaurants.RestaurantRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CashierRepository cashierRepository;
    private final RestaurantRepository restaurantRepository;
    private final CourierRepository courierRepository;
    private final CustomerRepository customerRepository;
    private final OrderMapper orderMapper;

    private void validateProduct(Product product, CartItem cartItem) {
        if (!product.getIsActive()) {
            throw new ProductNotFoundException("product not found.");
        }

        if (!product.getIsAvailable()) {
            throw new OutOfStockException(product.getName() + " is out of stock");
        }

        if (product.getQuantity() < cartItem.getQuantity()) {
            throw new InsufficientQuantityException(
                    "Only " + product.getQuantity() + " of '" + product.getName() + "' is available"
            );
        }
    }

    private Order placeOrderAndReserveStock(
            Set<CartItem> cartItems,
            Map<UUID, Product> products,
            Restaurant restaurant,
            Customer customer
    ) {
        int totalPrice = 0;
        Order order = new Order();

        for (CartItem cartItem : cartItems) {
            Product product = Optional.ofNullable(products.get(cartItem.getProduct().getId()))
                    .orElseThrow(() -> new ProductNotFoundException("product not found."));

            validateProduct(product, cartItem);

            product.setQuantity(product.getQuantity() - cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());

            Integer unitPrice = product.getPrice();
            orderItem.setUnitPrice(unitPrice);
            totalPrice += cartItem.getQuantity() * unitPrice;

            order.getOrderItems().add(orderItem);
        }

        order.setTotalPrice(totalPrice);
        order.setRestaurant(restaurant);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);

        return order;
    }

    @Transactional
    public OrderResponseDto createOrder(
            UUID userId
    ) {

        Cart cart = cartRepository.findByCustomerIdWithItems(userId)
                .orElseThrow(
                        () -> new CartNotFoundException("cart not found")
                );

        Set<CartItem> cartItems = cart.getCartItems();
        if (cartItems.isEmpty()) {
            throw new EmptyCartException("Cart is empty.");
        }

        Set<UUID> productIds = cartItems.stream()
                .map(ci -> ci.getProduct().getId())
                .collect(Collectors.toSet());

        Map<UUID, Product> products = productRepository.findAllForUpdate(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        if (products.size() != productIds.size()) {
            throw new ProductNotFoundException("One or more products no longer exist.");
        }

        Restaurant restaurant = products.values().iterator().next().getRestaurant();

        Order order = placeOrderAndReserveStock(
                cartItems,
                products,
                restaurant,
                cart.getCustomer()
        );

        cartRepository.delete(cart);
        orderRepository.save(order);

        return orderMapper.toOrderResponseDto(order);
    }

    @Transactional
    public void acceptOrder(
            String email,
            UUID restaurantId,
            UUID orderId
    ) {
        Order order = orderRepository.findByIdAndRestaurantId(orderId, restaurantId)
                .orElseThrow(() -> new OrderNotFoundException("order not found."));

        cashierRepository.findByUserEmailAndRestaurantId(email, restaurantId)
                .orElseThrow(() -> new CashierNotFoundException("cashier not found"));

        if (!order.getStatus().equals(OrderStatus.PENDING)) {
            throw new InvalidOrderStatusException("Only pending orders can be accepted.");
        }

        order.setStatus(OrderStatus.ACCEPTED);
    }

    @Transactional
    public OrderResponseDto dispatchOrder(
            String email,
            UUID restaurantId,
            UUID orderId,
            UUID courierId
    ) {
        cashierRepository.findByUserEmailAndRestaurantId(email, restaurantId)
                .orElseThrow(
                        () -> new ForbiddenOperationException("not allowed to manage this restaurant's orders.")
                );

        Order order = orderRepository.findByIdAndRestaurantId(orderId, restaurantId)
                .orElseThrow(() -> new OrderNotFoundException("order not found."));

        Courier courier = courierRepository.findByIdAndRestaurantId(courierId, restaurantId)
                .orElseThrow(() -> new CourierNotFoundException("courier not found."));

        if (!order.getStatus().equals(OrderStatus.ACCEPTED)) {
            throw new InvalidOrderStatusException("Only accepted orders can be dispatched.");
        }

        order.dispatch(courier);

        return orderMapper.toOrderResponseDto(order);
    }


    @Transactional
    public void deliverOrder(
            String email,
            UUID orderId
    ) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("order not found"));

        if (order.getCourier() == null || !order.getCourier().getUser().getEmail().equals(email)) {
            throw new ForbiddenOperationException("You are not assigned to this order.");
        }

        if (!order.getStatus().equals(OrderStatus.OUT_FOR_DELIVERY)) {
            throw new InvalidOrderStatusException("Only orders out for delivery can be marked as delivered.");
        }

        order.setStatus(OrderStatus.DELIVERED);
    }

    @Transactional
    public void cancelOrder(
            String email,
            UUID restaurantId,
            UUID orderId
    ) {
        Order order = orderRepository.findByIdAndRestaurantId(orderId, restaurantId)
                .orElseThrow(() -> new OrderNotFoundException("order not found."));

        boolean isCustomer = email.equals(order.getCustomer().getUser().getEmail());

        boolean isAssignedCashier = order.getCashier() != null
                && email.equals(order.getCashier().getUser().getEmail());

        if (!isCustomer && !isAssignedCashier) {
            throw new ForbiddenOperationException("You don not have permission to cancel this order.");
        }

        if (
                isCustomer &&
                        order.getStatus() != OrderStatus.PENDING
        ) {
            throw new InvalidOrderStatusException("You can only cancel pending orders.");
        }

        if (
                isAssignedCashier &&
                        order.getStatus() != OrderStatus.PENDING &&
                        order.getStatus() != OrderStatus.ACCEPTED
        ) {
            throw new InvalidOrderStatusException("You can only cancel pending or accepted orders.");
        }

        order.setStatus(OrderStatus.CANCELLED);
    }

    public Page<OrderResponseDto> getRestaurantOrders(
            String email,
            UUID restaurantId,
            Pageable pageable
    ) {
        Cashier cashier = cashierRepository.findByUserEmail(email)
                .orElseThrow(() -> new ForbiddenOperationException("You are not authorized to perform this action"));

        if (!restaurantId.equals(cashier.getRestaurant().getId())) {
            throw new ForbiddenOperationException("You are not authorized to perform this action");
        }

        Page<Order> restaurantOrders = orderRepository.findByRestaurantId(restaurantId, pageable);

        return restaurantOrders
                .map(orderMapper::toOrderResponseDto);
    }

    public Page<OrderResponseDto> getOrdersByCustomer(
            UUID userId,
            OrderStatus status,
            Pageable pageable
    ) {
        Page<Order> orders = orderRepository.findByCustomerIdAndStatus(userId, status, pageable);
        return orders
                .map(orderMapper::toOrderResponseDto);
    }
}