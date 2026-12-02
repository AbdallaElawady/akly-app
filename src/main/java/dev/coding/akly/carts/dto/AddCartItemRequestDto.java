package dev.coding.akly.carts.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddCartItemRequestDto {

    @NotNull(message = "Product Id is required.")
    private UUID productId;

    @NotNull(message = "quantity is required.")
    @Positive(message = "quantity must be a greater than 0.")
    @Max(value = 20, message = "quantity must not exceed 20")
    private Integer quantity;
}
