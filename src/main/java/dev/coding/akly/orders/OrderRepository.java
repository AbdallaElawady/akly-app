package dev.coding.akly.orders;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findByRestaurantId(UUID restaurantId, Pageable pageable);

    Optional<Order> findByIdAndRestaurantId(UUID orderId, UUID restaurantId);

    @Query("""
                SELECT o
                FROM Order o
                WHERE o.customer.id = :customerId AND
                    (:status is null OR o.status = :status)
            """)
    Page<Order> findByCustomerIdAndStatus(@Param("customerId") UUID customerId,
                                          @Param("status") OrderStatus status,
                                          Pageable pageable);
}
