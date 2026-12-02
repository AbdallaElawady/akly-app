package dev.coding.akly.products.dto;

import dev.coding.akly.images.Image;
import dev.coding.akly.images.dto.ImageResponseDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDto {

    private UUID id;

    private String name;

    private String description;

    private Integer price;

    private UUID restaurantId;

    private List<ImageResponseDto> imageDtos;
}
