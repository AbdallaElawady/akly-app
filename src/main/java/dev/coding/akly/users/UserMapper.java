package dev.coding.akly.users;

import dev.coding.akly.customers.dto.CreateCustomerRequestDto;
import dev.coding.akly.users.dtos.UserRegisterDto;
import dev.coding.akly.users.dtos.UserResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    public User fromUserRegisterDto(
            UserRegisterDto dto
    ) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        return user;
    }

    public UserResponseDto toUserResponseTo(
            User user,
            String imageUrl
    ) {
        UserResponseDto responseDto = new UserResponseDto();
        responseDto.setId(user.getId());
        responseDto.setEmail(user.getEmail());
        responseDto.setName(user.getName());
        responseDto.setImageUrl(imageUrl);

        return responseDto;
    }
}
