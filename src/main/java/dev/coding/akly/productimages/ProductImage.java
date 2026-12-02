package dev.coding.akly.productimages;

import dev.coding.akly.images.Image;
import dev.coding.akly.products.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "product_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @OneToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.REFRESH},
            orphanRemoval = true
    )
    @JoinColumn(name = "image_id", nullable = false, unique = true)
    private Image image;

    @Column(name = "is_primary")
    private boolean isPrimary;

    @Column(name = "display_order")
    private Integer displayOrder;
}

