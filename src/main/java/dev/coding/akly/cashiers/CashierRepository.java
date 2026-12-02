package dev.coding.akly.cashiers;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CashierRepository extends JpaRepository<Cashier, UUID> {

    Optional<Cashier> findByRestaurantId(UUID restaurantId);

    Optional<Cashier> findByUserEmail(String email);

    Optional<Cashier> findByUserEmailAndRestaurantId(String email, UUID restaurantId);
}
