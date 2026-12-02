package dev.coding.akly.cashiers.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateCashierResponseDto {

    public UUID id;

    public String email;

    public String name;

    public UUID restaurantId;
}
