package dev.coding.akly.couriers;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CourierRepository extends JpaRepository<Courier, UUID> {

    Optional<Courier> findByIdAndRestaurantId(UUID courierId, UUID restaurantId);
}
