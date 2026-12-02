package dev.coding.akly.couriers;

import dev.coding.akly.couriers.dto.CreateCourierResponseDto;
import org.springframework.stereotype.Component;

@Component
public class CourierMapper {


    public CreateCourierResponseDto toCreateCourierResponseDto(Courier courier) {
        CreateCourierResponseDto dto = new CreateCourierResponseDto();
        dto.setId(courier.getId());
        dto.setName(courier.getUser().getName());
        dto.setEmail(courier.getUser().getEmail());
        dto.setRestaurantId(courier.getRestaurant().getId());

        return dto;
    }
}
