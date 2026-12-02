package dev.coding.akly.users;

import dev.coding.akly.users.dtos.UserResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/{userId}/profile-picture")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto editProfilePicture(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("userId")UUID userId,
            @RequestParam("image")MultipartFile image
    ) throws IOException {
        return userService.changeProfilePicture(
                userDetails.getUsername(),
                userId,
                image
        );
    }
}
