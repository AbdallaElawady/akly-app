package dev.coding.akly.restaurants;

import dev.coding.akly.managers.Manager;
import dev.coding.akly.products.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "restaurants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

//    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//    private Image image;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "description", nullable = false)
    private String description;

    @OneToOne(mappedBy = "restaurant")
    private Manager manager;

    @OneToMany(mappedBy = "restaurant", fetch = FetchType.LAZY)
    private Set<Product> products = new HashSet<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
