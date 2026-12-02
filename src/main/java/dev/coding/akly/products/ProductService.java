package dev.coding.akly.products;

import dev.coding.akly.exceptions.ProductNotFoundException;
import dev.coding.akly.exceptions.RestaurantNotFoundException;
import dev.coding.akly.exceptions.UserNotFoundException;
import dev.coding.akly.images.Image;
import dev.coding.akly.images.ImageService;
import dev.coding.akly.productimages.ProductImage;
import dev.coding.akly.products.dto.*;
import dev.coding.akly.restaurants.Restaurant;
import dev.coding.akly.restaurants.RestaurantRepository;
import dev.coding.akly.users.User;
import dev.coding.akly.users.UserRepository;
import dev.coding.akly.users.UserRole;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final RestaurantRepository restaurantRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ImageService imageService;
    private final TransactionTemplate transactionTemplate;
    private final ProductMapper productMapper;

    private void verifyOwnership(String email, UUID restaurantId, UUID productId) {
        restaurantRepository.findByIdAndManagerEmail(restaurantId, email)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found.")
                );

        productRepository.findByIdAndRestaurantIdAndIsActive(productId, restaurantId, true)
                .orElseThrow(
                        () -> new ProductNotFoundException("product not found.")
                );
    }

    private ProductResponseDto attachImage(
            UUID restaurantId,
            UUID productId,
            Image image,
            boolean isPrimary,
            Integer displayOrder
    ) {
        Product product = productRepository
                .findByIdAndRestaurantIdAndIsActive(productId, restaurantId, true)
                .orElseThrow(() -> new ProductNotFoundException("product not found."));

        boolean markPrimary = isPrimary || product.getImages().isEmpty();
        if (markPrimary) {
            product.getImages().forEach(i -> i.setPrimary(false));
            productRepository.flush();
        }

        ProductImage productImage = new ProductImage();
        productImage.setImage(image);
        productImage.setPrimary(markPrimary);
        productImage.setDisplayOrder(displayOrder);
        product.addImage(productImage);

        return productMapper.toProductResponseDto(product);
    }

    private void handleDeleteImage(Image uploadedImage) {
        try {
            imageService.deleteImage(uploadedImage.getImageKey());
        } catch (Exception ex) {
            log.warn("Failed to clean up uploaded image {}", uploadedImage.getImageKey());
        }
    }

    @Transactional
    public ProductResponseDto addProduct(
            String userEmail,
            UUID restaurantId,
            CreateProductRequestDto dto
    ) {

        Restaurant restaurant = restaurantRepository.findByIdAndManagerEmail(restaurantId, userEmail)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found exception.")
                );

        Product productToAdd = productMapper.fromCreateProductRequestDto(dto);
        productToAdd.setRestaurant(restaurant);
        productToAdd.setIsActive(true);
        productToAdd.setIsAvailable(true);

        Product addedProduct = productRepository.save(productToAdd);

        return productMapper.toProductResponseDto(addedProduct);
    }

    public ProductResponseDto getProduct(
            UUID restaurantId,
            UUID productId
    ) {
        Product product = productRepository.findByIdAndRestaurantIdAndIsActive(productId, restaurantId, true)
                .orElseThrow(
                        () -> new ProductNotFoundException("product not found.")
                );

        return productMapper.toProductResponseDto(product);
    }

    public Page<GetPageProductResponseDto> getAllActiveByRestaurantId(
            UUID restaurantId,
            Pageable pageable
    ) {
        restaurantRepository.findByIdAndIsActive(restaurantId, true)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found.")
                );

        Page<Product> foundProducts = productRepository.findAllByRestaurantIdAndIsActive(restaurantId, true, pageable);

        return foundProducts
                .map(productMapper::toGetPageProductResponseDto);
    }

    @Transactional
    public void deleteProduct(
            String userEmail,
            UUID restaurantId,
            UUID productId
    ) {
        User user = userRepository.findByEmail(userEmail)
                        .orElseThrow(
                                () -> new UserNotFoundException("user not found")
                        );

        Product product = productRepository.findByIdAndRestaurantIdAndIsActive(productId, restaurantId, true)
                .orElseThrow(
                        () -> new ProductNotFoundException("product not found.")
                );

        if (user.getRole().getName().equals(UserRole.ADMIN)) {
            product.setIsActive(false);
            return;
        }

        restaurantRepository.findByIdAndManagerEmail(restaurantId, userEmail)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found exception.")
                );

        product.setIsActive(false);
    }

    @Transactional
    void changeProductStatus(
            String email,
            UUID restaurantId,
            UUID productId
    ) {

        restaurantRepository.findByIdAndManagerEmail(restaurantId, email)
                .orElseThrow(
                        () -> new RestaurantNotFoundException("restaurant not found")
                );

        Product product = productRepository.findByIdAndRestaurantIdAndIsActive(productId, restaurantId, true)
                .orElseThrow(
                        () -> new ProductNotFoundException("product not found")
                );

        product.setIsAvailable(!product.getIsAvailable());
    }

    public ProductResponseDto addProductImages(
            String email,
            UUID restaurantId,
            UUID productId,
            MultipartFile image,
            boolean isPrimary,
            Integer displayOrder
    ) throws IOException {
        verifyOwnership(email, restaurantId, productId);

        Image uploadedImage = imageService.uploadImage(
                image,
                "images/products"
        );

        try {
            return transactionTemplate.execute(state ->
                    attachImage(restaurantId, productId, uploadedImage, isPrimary, displayOrder));
        } catch (Exception ex) {
            handleDeleteImage(uploadedImage);
            throw ex;
        }
    }

}
