package dev.coding.akly.images.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageResponseDto {

    private String imageKey;

    private String imageUrl;

    private boolean isPrimary;

    private Integer displayOrder;
}
