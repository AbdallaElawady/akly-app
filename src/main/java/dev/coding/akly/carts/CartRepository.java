package dev.coding.akly.carts;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends JpaRepository<Cart, UUID> {

    @Query("""
        SELECT c FROM Cart c JOIN FETCH c.customer cu WHERE cu.user.email = :email
    """)
    Optional<Cart> findByUserEmail(@Param("email") String email);

    @Query("""
        SELECT c
        FROM Cart c
        LEFT JOIN FETCH c.cartItems
        WHERE c.customer.id = :userId
    """)
    Optional<Cart> findByCustomerIdWithItems(@Param("userId") UUID userId);
}
