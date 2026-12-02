package dev.coding.akly.products.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GetPageProductResponseDto {

    private UUID id;

    private String name;

    private String description;

    private Integer price;

    private UUID restaurantId;
}
