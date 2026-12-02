package dev.coding.akly.couriers.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.boot.internal.Abstract;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateCourierResponseDto {

    public UUID id;

    public String email;

    public String name;

    public UUID restaurantId;
}
