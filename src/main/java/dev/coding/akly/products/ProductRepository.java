package dev.coding.akly.products;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Page<Product> findAllByRestaurantIdAndIsActive(
            UUID restaurantId,
            boolean isActive,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Product p
        SET p.isActive = false
        WHERE p.restaurant.id = :restaurantId AND p.isActive = true
    """)
    void deactivateAllByRestaurantId(@Param("restaurantId") UUID restaurantId);

    Optional<Product> findByIdAndRestaurantIdAndIsActive(UUID productId,
                                                         UUID restaurantId,
                                                         boolean isActive);

    Optional<Product> findByIdAndIsActive(UUID productId,
                                          boolean isActive);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.id in :ids
        ORDER BY p.id
    """)
    List<Product> findAllForUpdate(@Param("ids")Collection<UUID> ids);
}
