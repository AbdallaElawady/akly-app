package dev.coding.akly.managers.dto;

import dev.coding.akly.users.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateManagerResponseDto {

    private UUID id;

    private String name;

    private String email;

    private String role;
}
