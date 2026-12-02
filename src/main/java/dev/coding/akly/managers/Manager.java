package dev.coding.akly.managers;

import dev.coding.akly.restaurants.Restaurant;
import dev.coding.akly.users.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.UUID;

@Entity
@Table(name = "managers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Manager {

    @Id
    private UUID id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne
    @JoinColumn(name = "restaurant_id", unique = true)
    private Restaurant restaurant;

    public void addRestaurant(Restaurant restaurant) {
        this.setRestaurant(restaurant);
        restaurant.setManager(this);
    }

    public void removeRestaurant(Restaurant restaurant) {
        this.setRestaurant(null);
        restaurant.setManager(null);
    }
}
