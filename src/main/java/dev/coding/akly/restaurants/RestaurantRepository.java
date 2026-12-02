package dev.coding.akly.restaurants;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    Optional<Restaurant> findByIdAndIsActive(UUID restaurantId, boolean isActive);

    @Query("""
        SELECT r FROM Restaurant r JOIN FETCH r.manager m WHERE r.id = :id AND m.user.email = :email
    """)
    Optional<Restaurant> findByIdAndManagerEmail(@Param("id") UUID id, @Param("email") String email);

    @Query("""
        SELECT r FROM Restaurant r JOIN FETCH Manager m WHERE m.user.email = :email
    """)
    Optional<Restaurant> findByManagerEmail(@Param("email") String email);

    Page<Restaurant> findAllByIsActive(Pageable pageable, boolean isActive);
}
