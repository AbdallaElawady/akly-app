package dev.coding.akly.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.bind.annotation.PostMapping;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequestDto {

    @NotBlank(message = "name is a required field.")
    private String name;

    @NotBlank(message = "description is a required field.")
    private String description;

    @NotNull(message = "price is a required field.")
    @Positive(message = "price must be greater than 0.")
    private Integer price;

    @NotNull(message = "quantity is a required field.")
    @Positive(message = "quantity must be greater then 0")
    private Integer quantity;
}
