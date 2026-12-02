package dev.coding.akly.managers;

import dev.coding.akly.managers.dto.CreateManagerResponseDto;
import lombok.*;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class ManagerMapper {

    public CreateManagerResponseDto toCreateManagerResponseDto(
            Manager manager
    ) {
        CreateManagerResponseDto dto = new CreateManagerResponseDto();
        dto.setId(manager.getId());
        dto.setName(manager.getUser().getName());
        dto.setEmail(manager.getUser().getEmail());
        dto.setRole(manager.getUser().getRole().getName().name());

        return dto;
    }
}
