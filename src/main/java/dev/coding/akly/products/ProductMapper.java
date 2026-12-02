package dev.coding.akly.products;

import dev.coding.akly.images.ImageUtils;
import dev.coding.akly.images.dto.ImageResponseDto;
import dev.coding.akly.products.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final ImageUtils imageUtils;

    public Product fromCreateProductRequestDto(
            CreateProductRequestDto dto
    ) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());

        return product;
    }

    public GetPageProductResponseDto toGetPageProductResponseDto(
            Product product
    ) {
        GetPageProductResponseDto dto = new GetPageProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setRestaurantId(product.getRestaurant().getId());

        return dto;
    }

    public ProductResponseDto toProductResponseDto(
            Product product
    ) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setRestaurantId(product.getRestaurant().getId());

        List<ImageResponseDto> imageDto = product.getImages()
                .stream()
                .map((image) -> new ImageResponseDto(
                        image.getImage().getImageKey(),
                        imageUtils.getImageUrl(image.getImage().getImageKey()),
                        image.isPrimary(),
                        image.getDisplayOrder()
                ))
                .toList();
        dto.setImageDtos(imageDto);

        return dto;
    }
}
